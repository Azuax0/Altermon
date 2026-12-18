extends GutTest

func test_a_planned_strategy_wins_with_21_health() -> void:
	var duel := Duel.new()
	var health := [35, 29, 26, 21, 21, 21]
	var enemy := [34, 32, 24, 16, 4, 0]
	var actions := ["pulse", "anchor", "pulse", "pulse", "break", "pulse"]
	for i in actions.size():
		var preview := duel.preview(actions[i])
		var result := duel.play(actions[i])
		assert_true(result.ok)
		assert_eq(result.dealt, preview.dealt)
		assert_eq(result.received, preview.received)
		assert_eq(duel.player_hp, health[i])
		assert_eq(duel.enemy_hp, enemy[i])
	assert_eq(duel.outcome, "win")
	assert_eq(duel.turn, 6)

func test_repeating_either_basic_action_loses() -> void:
	for action in ["pulse", "anchor"]:
		var duel := Duel.new()
		for i in range(30):
			duel.play(action)
		assert_eq(duel.outcome, "loss", action)
		assert_eq(duel.player_hp, 0)
		assert_eq(duel.enemy_hp, 2)
		assert_eq(duel.turn, 5 if action == "pulse" else 20)

func test_illegal_actions_leave_everything_unchanged() -> void:
	var duel := Duel.new()
	for energy in [0, 1]:
		duel.momentum = energy
		for action in ["break", "unknown"]:
			assert_false(duel.play(action).ok)
			assert_eq([duel.player_hp, duel.enemy_hp, duel.turn, duel.momentum], [40, 42, 0, energy])

func test_defense_expires_and_never_heals() -> void:
	var duel := Duel.new()
	duel.play("anchor")
	assert_eq(duel.player_hp, 40)
	duel.play("pulse")
	assert_eq(duel.player_hp, 26)
	assert_eq(duel.enemy_hp, 32)

func test_break_spends_exactly_two_and_advances_intention() -> void:
	var duel := Duel.new()
	duel.play("anchor")
	duel.play("anchor")
	var result := duel.play("break")
	assert_true(result.interrupted)
	assert_eq([duel.player_hp, duel.enemy_hp, duel.momentum], [34, 26, 0])
	assert_eq(duel.intent().damage, 5)

func test_any_fatal_action_prevents_retaliation_and_terminal_replay() -> void:
	for spec in [["pulse",8], ["anchor",2], ["break",12]]:
		var duel := Duel.new()
		duel.player_hp = 1
		duel.enemy_hp = spec[1]
		duel.turn = 1
		duel.momentum = 2
		assert_eq(duel.preview(spec[0]).received, 0)
		duel.play(spec[0])
		assert_eq(duel.player_hp, 1)
		assert_eq(duel.outcome, "win")
		assert_false(duel.play("pulse").ok)
		assert_eq(duel.turn, 2)

func test_momentum_caps_without_forbidding_basic_actions() -> void:
	var duel := Duel.new()
	for i in range(4):
		duel.play("anchor")
	assert_eq(duel.momentum, 3)
	assert_true(duel.can_play("pulse"))
	assert_true(duel.can_play("anchor"))

func test_partial_defense_can_be_fatal() -> void:
	var duel := Duel.new()
	duel.turn = 1
	duel.player_hp = 6
	duel.play("anchor")
	assert_eq(duel.player_hp, 0)
	assert_eq(duel.outcome, "loss")

func test_forecasts_are_side_effect_free_and_match_the_next_action() -> void:
	var duel := Duel.new()
	for action in ["anchor", "pulse", "break", "anchor", "pulse"]:
		var before := [duel.player_hp, duel.enemy_hp, duel.turn, duel.momentum, duel.outcome]
		for choice in ["pulse", "anchor", "break"]:
			var preview := duel.preview(choice)
			assert_eq(preview.allowed, duel.can_play(choice))
		assert_eq([duel.player_hp, duel.enemy_hp, duel.turn, duel.momentum, duel.outcome], before)
		var expected_intent := duel.intent().duplicate()
		var preview := duel.preview(action)
		var result := duel.play(action)
		assert_true(result.ok)
		assert_eq(result.intent, expected_intent, "Report describes the intention that was resolved")
		assert_eq(result.dealt, preview.dealt)
		assert_eq(result.received, preview.received)
		assert_eq(duel.intent(), Duel.INTENTS[duel.turn % 3])

func test_defeat_is_terminal_for_every_action() -> void:
	var duel := Duel.new()
	for i in range(5):
		duel.play("pulse")
	assert_eq(duel.outcome, "loss")
	var final_state := [duel.player_hp, duel.enemy_hp, duel.turn, duel.momentum, duel.outcome]
	for action in ["pulse", "anchor", "break"]:
		assert_false(duel.can_play(action))
		assert_false(duel.preview(action).allowed)
		assert_false(duel.play(action).ok)
		assert_eq([duel.player_hp, duel.enemy_hp, duel.turn, duel.momentum, duel.outcome], final_state)
