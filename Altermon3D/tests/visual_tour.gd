extends Node
## Rendered walkthrough. Run the project with -- --tour; no legacy resources.
var game: Node3D

func run(root: Node3D) -> void:
	game = root
	game.muted = true
	game.ambience.stop()
	await get_tree().create_timer(1.5).timeout
	await capture("01-village")
	game.player.drive_override = true
	for point in [Vector3(3, 0, 5.4), Vector3(8.1, 0, 5.4), Vector3(8.1, 1.2, -1.4), Vector3(9.1, 1.2, -2.4)]:
		if not await walk_to(point):
			push_error("TOUR blocked before %s at %s" % [point, game.player.position])
			await capture("blocked")
			get_tree().quit(1)
			return
	game.player.drive_vector = Vector3.ZERO
	await get_tree().create_timer(0.6).timeout
	await capture("02-garden")
	var interact := InputEventAction.new()
	interact.action = "interact"
	interact.pressed = true
	game._unhandled_input(interact)
	await get_tree().create_timer(0.8).timeout
	if game.mode != "battle":
		push_error("TOUR encounter did not open")
		get_tree().quit(1)
		return
	await capture("03-battle")
	await game.take_action("pulse")
	await capture("04-overload")
	for action in ["anchor", "pulse", "pulse", "break", "pulse"]:
		await game.take_action(action)
		await get_tree().create_timer(0.15).timeout
	await capture("05-result")
	if game.mode != "result" or game.duel.outcome != "win":
		push_error("TOUR expected victory")
		get_tree().quit(1)
		return
	await game.return_to_village()
	await get_tree().create_timer(0.5).timeout
	await capture("06-return")
	var help := InputEventAction.new()
	help.action = "help"
	help.pressed = true
	game._unhandled_input(help)
	await capture("07-help")
	print("TOUR PASS: walked from village up the ramp, triggered encounter, won in 6 turns, returned; 7 screenshots.")
	get_tree().quit(0)

func walk_to(destination: Vector3) -> bool:
	var elapsed := 0.0
	while elapsed < 9.0:
		var offset: Vector3 = destination - game.player.position
		offset.y = 0
		if offset.length() < 0.22:
			game.player.drive_vector = Vector3.ZERO
			return true
		game.player.drive_vector = offset.normalized()
		await get_tree().physics_frame
		elapsed += 1.0 / Engine.physics_ticks_per_second
	return false

func capture(slug: String) -> void:
	await RenderingServer.frame_post_draw
	var picture := get_viewport().get_texture().get_image()
	var path := "res://artifacts/tour-%s.png" % slug
	var error := picture.save_png(path)
	if error != OK:
		push_error("Could not write %s: %s" % [path, error])
	print("TOUR capture: ", path)
