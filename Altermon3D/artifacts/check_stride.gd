extends SceneTree

var failed := false

func _initialize() -> void:
	call_deferred("run")

func check(condition: bool, message: String) -> void:
	print(("PASS: " if condition else "FAIL: ") + message)
	failed = failed or not condition

func frames(count: int) -> void:
	for frame in range(count):
		await physics_frame
		await process_frame

func run() -> void:
	var game: Node3D = load("res://main.tscn").instantiate()
	root.add_child(game)
	game.muted = true
	game.ambience.stop()
	var explorer: Explorer = game.player
	explorer.drive_override = true
	await frames(5)
	check(explorer.limbs.size() == 4, "All four imported limb groups are cached")
	var start_distance := explorer.distance_walked
	explorer.drive_vector = Vector3.RIGHT
	var peak_swing := 0.0
	for frame in range(45):
		await frames(1)
		for i in explorer.limbs.size():
			var difference := explorer.limb_rest[i].basis.inverse() * explorer.limbs[i].basis
			peak_swing = maxf(peak_swing, difference.get_rotation_quaternion().get_angle())
	check(explorer.distance_walked > start_distance + 2.0, "The animated character actually moves")
	check(peak_swing > 0.3 and peak_swing < 0.43, "Leg swing stays within the intended walking amplitude")
	for i in explorer.limbs.size():
		check(explorer.limbs[i].position.is_equal_approx(explorer.limb_rest[i].origin), "%s retains its imported pivot" % explorer.limbs[i].name)
		check(explorer.limbs[i].basis.get_scale().is_equal_approx(explorer.limb_rest[i].basis.get_scale()), "%s retains its imported scale" % explorer.limbs[i].name)
	explorer.drive_vector = Vector3.ZERO
	await frames(60)
	for i in explorer.limbs.size():
		check(explorer.limbs[i].transform.is_equal_approx(explorer.limb_rest[i]), "%s returns smoothly to its imported rest pose" % explorer.limbs[i].name)
	explorer.position = Vector3(17.3, 0.1, 0)
	explorer.velocity = Vector3.ZERO
	explorer.drive_vector = Vector3.RIGHT
	await frames(100)
	check(explorer.is_on_wall(), "The boundary blocks the capsule")
	check(explorer.stride_blend < 0.001, "Holding movement against a wall does not keep walking in place")
	print("STRIDE CHECK: " + ("FAILED" if failed else "PASSED"))
	game.queue_free()
	await process_frame
	quit(1 if failed else 0)
