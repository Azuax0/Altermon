extends GutTest

var game

const WINNING_ACTIONS := ["pulse", "anchor", "pulse", "pulse", "break", "pulse"]

func before_each() -> void:
	game = load("res://main.tscn").instantiate()
	game.animations = false
	add_child_autofree(game)
	game.muted = true
	game.ambience.stop()
	await wait_physics_frames(3)

func press_key(code: Key) -> void:
	var event := InputEventKey.new()
	event.keycode = code
	event.pressed = true
	get_viewport().push_input(event)
	event = InputEventKey.new()
	event.keycode = code
	event.pressed = false
	get_viewport().push_input(event)

func click_button(button: Button) -> void:
	# Use the upper-left corner, outside the centered help panel. This exercises
	# the button behind the overlay and the controller's modal guard.
	var point := button.get_global_rect().position + Vector2(12, 12)
	var motion := InputEventMouseMotion.new()
	motion.position = point
	motion.global_position = point
	get_viewport().push_input(motion, true)
	for is_down in [true, false]:
		var event := InputEventMouseButton.new()
		event.button_index = MOUSE_BUTTON_LEFT
		event.pressed = is_down
		event.position = point
		event.global_position = point
		get_viewport().push_input(event, true)

func assert_village_ready() -> void:
	assert_eq(game.mode, "explore")
	assert_true(game.player.active and game.world.visible and game.player.visible)
	assert_true(game.companion.visible and game.hud.exploration.visible)
	assert_false(game.arena.visible or game.hud.result_panel.visible or game.hud.fight.visible)
	assert_false(game.camera.battle)
	assert_false(game.busy)
	assert_eq(game.player.velocity, Vector3.ZERO)
	assert_eq(game.player.drive_vector, Vector3.ZERO)
	assert_almost_eq(game.fade.modulate.a, 0.0, 0.01)

func test_victory_return_and_three_clean_replays() -> void:
	for cycle in range(3):
		await game.begin_battle()
		assert_eq(game.mode, "battle")
		assert_false(game.player.active)
		assert_true(game.arena.visible)
		assert_eq([game.duel.player_hp,game.duel.enemy_hp,game.duel.momentum,game.duel.turn], [40,42,0,0])
		for action in WINNING_ACTIONS:
			await game.take_action(action)
		assert_eq(game.mode, "result")
		assert_true(game.hud.result_panel.visible)
		assert_eq(game.completed, cycle + 1)
		assert_eq(game.hud.health_a.value, 21.0)
		assert_eq(game.hud.health_b.value, 0.0)
		game.hud.buttons.pulse.pressed.emit()
		assert_eq(game.completed, cycle + 1, "Result cannot award the same victory twice")
		press_key(KEY_ESCAPE)
		assert_village_ready()

func test_defeat_and_retreat_both_allow_a_fresh_encounter() -> void:
	await game.begin_battle()
	for i in range(5):
		await game.take_action("pulse")
	assert_eq(game.duel.outcome, "loss")
	assert_eq(game.completed, 0)
	assert_true(game.hud.result_panel.visible)
	press_key(KEY_ESCAPE)
	assert_village_ready()
	await game.begin_battle()
	await game.take_action("anchor")
	press_key(KEY_ESCAPE)
	assert_village_ready()
	await game.begin_battle()
	assert_eq(game.duel.turn, 0)
	assert_eq(game.duel.player_hp, 40)
	assert_eq(game.duel.momentum, 0)

func test_resolving_action_rejects_double_input_and_retreat() -> void:
	await game.begin_battle()
	game.animations = true
	game.hud.buttons.pulse.pressed.emit()
	game.hud.buttons.anchor.pressed.emit()
	press_key(KEY_1)
	press_key(KEY_ESCAPE)
	assert_true(game.busy)
	assert_eq(game.duel.turn, 1)
	assert_eq(game.mode, "battle")
	for button in game.hud.buttons.values():
		assert_true(button.disabled, "No action is available during its animation")
	await wait_until(func(): return not game.busy, 2.0)
	assert_false(game.busy)
	assert_eq(game.duel.turn, 1)
	assert_eq(game.hud.health_a.value, 35.0)
	assert_eq(game.hud.health_b.value, 34.0)
	assert_almost_eq(game.fighter.position.x, 57.3, 0.01)
	assert_almost_eq(game.opponent.position.x, 62.5, 0.01)
	assert_almost_eq(game.fighter.rotation.z, 0.0, 0.01)
	assert_false(game.pulse_ring.visible)
	assert_false(game.hud.buttons.pulse.disabled)

func test_help_blocks_keyboard_buttons_and_retreat_then_back_only_closes_help() -> void:
	await game.begin_battle()
	press_key(KEY_F1)
	assert_true(game.hud.help_panel.visible)
	await wait_process_frames(2)
	press_key(KEY_1)
	click_button(game.hud.buttons.pulse)
	game.hud.buttons.pulse.pressed.emit()
	game.hud.buttons.anchor.pressed.emit()
	await game.take_action("pulse")
	game.hud.return_requested.emit()
	assert_eq(game.duel.turn, 0)
	assert_eq(game.mode, "battle")
	assert_false(game.player.active)
	press_key(KEY_ESCAPE)
	assert_false(game.hud.help_panel.visible)
	assert_eq(game.mode, "battle", "Closing help must not also retreat")
	click_button(game.hud.buttons.pulse)
	assert_eq(game.duel.turn, 1)
	press_key(KEY_2)
	assert_eq(game.duel.turn, 2, "Keyboard actions also resume after help closes")

func test_help_over_result_blocks_return_button_until_dismissed() -> void:
	await game.begin_battle()
	for action in WINNING_ACTIONS:
		await game.take_action(action)
	press_key(KEY_F1)
	assert_true(game.hud.help_panel.visible)
	game.hud.result_button.pressed.emit()
	assert_eq(game.mode, "result")
	press_key(KEY_ESCAPE)
	assert_false(game.hud.help_panel.visible)
	assert_eq(game.mode, "result")
	game.hud.result_button.pressed.emit()
	assert_village_ready()

func test_exploration_help_stops_movement_and_prevents_encounter() -> void:
	game.player.position = game.world.encounter
	press_key(KEY_F1)
	assert_true(game.hud.help_panel.visible)
	assert_false(game.player.active)
	press_key(KEY_E)
	await game.begin_battle()
	assert_eq(game.mode, "explore")
	assert_null(game.duel)
	game.hud.resume_requested.emit()
	assert_false(game.hud.help_panel.visible)
	assert_true(game.player.active)
	press_key(KEY_E)
	assert_eq(game.mode, "battle")
	assert_false(game.player.active)

func test_animated_transitions_reject_duplicate_requests() -> void:
	game.animations = true
	game.begin_battle()
	assert_eq(game.mode, "transition")
	assert_false(game.player.active)
	game.begin_battle()
	game.return_to_village()
	press_key(KEY_1)
	assert_null(game.duel)
	await wait_until(func(): return game.mode == "battle" and game.fade.modulate.a < 0.01, 1.5)
	assert_eq(game.duel.turn, 0)
	assert_false(game.world.visible)
	assert_true(game.arena.visible and game.camera.battle)
	game.return_to_village()
	assert_eq(game.mode, "transition")
	game.return_to_village()
	game.begin_battle()
	await wait_until(func(): return game.mode == "explore" and game.fade.modulate.a < 0.01, 1.5)
	assert_village_ready()

func test_help_opened_during_return_keeps_exploration_paused() -> void:
	await game.begin_battle()
	game.animations = true
	game.return_to_village()
	press_key(KEY_F1)
	assert_true(game.hud.help_panel.visible)
	await wait_until(func(): return game.mode == "explore" and game.fade.modulate.a < 0.01, 1.5)
	assert_false(game.player.active, "Help remains modal after the return fade")
	press_key(KEY_ESCAPE)
	assert_false(game.hud.help_panel.visible)
	assert_village_ready()
