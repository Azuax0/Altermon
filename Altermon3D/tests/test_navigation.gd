extends GutTest

# Exercise the production CharacterBody3D against the production village geometry.
# Only initial placement is teleported; every route runs through move_and_slide.
var village: Epitown
var explorer: Explorer
var camera: VillageCamera
var fixture: Node3D


func before_all() -> void:
	var controls: Node = load("res://scripts/game.gd").new()
	controls.configure_inputs()
	controls.free()


func before_each() -> void:
	fixture = Node3D.new()
	add_child_autofree(fixture)
	village = Epitown.new()
	fixture.add_child(village)
	camera = VillageCamera.new()
	fixture.add_child(camera)
	explorer = Explorer.new()
	explorer.drive_override = true
	explorer.camera = camera
	explorer.position = Vector3(0, 0.1, 8)
	fixture.add_child(explorer)
	camera.target = explorer
	await wait_physics_frames(5)


func after_each() -> void:
	for action in ["left", "right", "up", "down", "run"]:
		Input.action_release(action)


func _place(at: Vector3) -> void:
	explorer.drive_vector = Vector3.ZERO
	explorer.position = at
	explorer.velocity = Vector3.ZERO
	await wait_physics_frames(5)


func _drive(direction: Vector3, frames: int) -> Dictionary:
	explorer.drive_vector = direction
	var previous_y := explorer.position.y
	var sample := {"grounded": 0, "wall": 0, "largest_rise": 0.0, "largest_drop": 0.0}
	for frame in range(frames):
		await get_tree().physics_frame
		await get_tree().process_frame
		if explorer.is_on_floor():
			sample.grounded += 1
		if explorer.is_on_wall():
			sample.wall += 1
		var rise := explorer.position.y - previous_y
		sample.largest_rise = maxf(sample.largest_rise, rise)
		sample.largest_drop = maxf(sample.largest_drop, -rise)
		previous_y = explorer.position.y
	return sample


func test_turning_and_releasing_controls_stops_on_the_ground() -> void:
	await _drive(Vector3.RIGHT, 60)
	var corner := explorer.position
	assert_gt(corner.x, 3.2, "The explorer walks east across the plaza.")
	assert_almost_eq(corner.z, 8.0, 0.04)
	await _drive(Vector3.FORWARD, 45)
	assert_lt(explorer.position.z, corner.z - 2.3, "Turning north changes actual travel.")
	assert_lt(explorer.position.x - corner.x, 0.35, "The turn has no long sideways drift.")
	var facing := -explorer.visual.global_basis.z
	assert_gt(facing.dot(Vector3.FORWARD), 0.98, "The imported character turns with travel.")
	await _drive(Vector3.ZERO, 15)
	var stopped := explorer.position
	await _drive(Vector3.ZERO, 30)
	assert_lt(explorer.position.distance_to(stopped), 0.01, "Releasing movement comes to rest.")
	assert_true(explorer.is_on_floor())


func test_slide_around_a_wall_corner_without_clipping_or_getting_stuck() -> void:
	await _place(Vector3(-2.5, 0.1, -2.8))
	var blocked := await _drive(Vector3.FORWARD, 45)
	assert_gt(blocked.wall, 10, "The route first presses against the garden wall.")
	assert_gt(explorer.position.z, -3.94, "The capsule stays outside the wall.")
	assert_lt(explorer.position.z, -3.7)
	await _drive(Vector3(1, 0, -1), 58)
	assert_gt(explorer.position.x, -0.55, "Diagonal input slides along and past the corner.")
	await _drive(Vector3.FORWARD, 45)
	assert_lt(explorer.position.z, -5.5, "The same body reaches the far side of the wall.")
	assert_between(explorer.position.x, -0.58, 0.58, "The route exits through the real gap.")
	assert_almost_eq(explorer.position.y, 0.025, 0.06, "The wall was not climbed or crossed below ground.")
	gut.p("Wall corner endpoint: %s" % explorer.position)


func test_narrow_passage_can_be_crossed_in_both_directions_off_center() -> void:
	# 1.8 m opening, with a 0.6 m capsule deliberately 0.42 m off center.
	await _place(Vector3(0.42, 0.1, -2.4))
	var outward := await _drive(Vector3.FORWARD, 75)
	assert_lt(explorer.position.z, -6.6, "The full capsule clears the north side.")
	assert_almost_eq(explorer.position.x, 0.42, 0.04, "No wall deflects this valid route.")
	# Include the time needed to brake and reverse the northward velocity.
	var inward := await _drive(Vector3.BACK, 94)
	assert_gt(explorer.position.z, -2.4, "The explorer can return through the same passage.")
	assert_almost_eq(explorer.position.x, 0.42, 0.04)
	assert_eq(outward.wall + inward.wall, 0, "The passage has no hidden collision obstruction.")
	assert_true(explorer.is_on_floor())


func test_ramp_climb_and_descent_keep_ground_contact_without_a_ledge() -> void:
	await _place(Vector3(8.1, 0.1, 5.8))
	var ascent := await _drive(Vector3.FORWARD, 160)
	assert_lt(explorer.position.z, -2.2, "Walking reaches the raised encounter garden.")
	assert_almost_eq(explorer.position.y, 1.225, 0.07)
	assert_gte(ascent.grounded, 158, "Ascent stays grounded across both ramp joins.")
	assert_lt(ascent.largest_rise, 0.12, "There is no abrupt vertical step during ascent.")
	assert_eq(ascent.wall, 0, "The upper platform edge does not block the ramp.")
	gut.p("Ramp ascent: endpoint=%s, grounded=%d/160, largest rise=%.4f" % [explorer.position, ascent.grounded, ascent.largest_rise])
	var descent := await _drive(Vector3.BACK, 175)
	assert_gt(explorer.position.z, 5.5, "Walking down returns to the lower path.")
	assert_almost_eq(explorer.position.y, 0.025, 0.06)
	assert_gte(descent.grounded, 173, "Floor snapping keeps descent in contact with the ramp.")
	assert_lt(descent.largest_drop, 0.12, "Descending does not fall from a hidden ledge.")
	assert_eq(descent.wall, 0)
	gut.p("Ramp descent: endpoint=%s, grounded=%d/175, largest drop=%.4f" % [explorer.position, descent.grounded, descent.largest_drop])


func test_village_boundary_blocks_running_and_allows_turning_away() -> void:
	await _place(Vector3(17.3, 0.1, 0))
	Input.action_press("run")
	var boundary := await _drive(Vector3.RIGHT, 60)
	assert_gt(boundary.wall, 30)
	assert_between(explorer.position.x, 18.5, 18.7, "Running cannot cross the island boundary.")
	await _drive(Vector3.LEFT, 40)
	assert_lt(explorer.position.x, 15.6, "Reversing input frees the capsule from the wall.")
	assert_true(explorer.is_on_floor())


func test_directional_actions_follow_the_camera_and_diagonals_are_not_faster() -> void:
	explorer.drive_override = false
	var start := explorer.position
	var screen_up := -camera.global_basis.z
	screen_up.y = 0
	screen_up = screen_up.normalized()
	Input.action_press("up")
	await wait_physics_frames(60)
	Input.action_release("up")
	var forward_travel := explorer.position - start
	forward_travel.y = 0
	assert_gt(forward_travel.normalized().dot(screen_up), 0.995, "Up travels toward the camera's visible horizon.")
	assert_gt(forward_travel.length(), 3.2)
	await wait_physics_frames(15)
	start = explorer.position
	var screen_right := camera.global_basis.x
	screen_right.y = 0
	screen_right = screen_right.normalized()
	Input.action_press("right")
	await wait_physics_frames(60)
	Input.action_release("right")
	var right_travel := explorer.position - start
	right_travel.y = 0
	assert_gt(right_travel.normalized().dot(screen_right), 0.995, "Right travels to screen right.")
	await wait_physics_frames(15)
	start = explorer.position
	Input.action_press("up")
	Input.action_press("right")
	await wait_physics_frames(60)
	Input.action_release("up")
	Input.action_release("right")
	var diagonal_travel := explorer.position - start
	diagonal_travel.y = 0
	assert_almost_eq(diagonal_travel.length(), forward_travel.length(), 0.12, "Diagonal keys do not give an extra speed advantage.")


func _wheel(button: MouseButton, count: int) -> void:
	var event := InputEventMouseButton.new()
	event.button_index = button
	event.pressed = true
	for tick in range(count):
		camera._unhandled_input(event)


func test_camera_zoom_limits_and_battle_framing_restore_exploration_zoom() -> void:
	_wheel(MOUSE_BUTTON_WHEEL_UP, 30)
	await wait_physics_frames(90)
	assert_almost_eq(camera.size, 18.0, 0.12, "Wheel up reaches the near zoom limit.")
	_wheel(MOUSE_BUTTON_WHEEL_DOWN, 30)
	await wait_physics_frames(90)
	assert_almost_eq(camera.size, 29.0, 0.12, "Wheel down reaches the far zoom limit.")
	camera.battle = true
	_wheel(MOUSE_BUTTON_WHEEL_UP, 30)
	await wait_physics_frames(120)
	assert_almost_eq(camera.size, 15.0, 0.12, "The battle camera has its own framing.")
	assert_lt(camera.focus.distance_to(camera.battle_center), 0.1)
	camera.battle = false
	await wait_physics_frames(120)
	assert_almost_eq(camera.size, 29.0, 0.12, "Battle wheel events do not overwrite exploration zoom.")
	assert_lt(camera.focus.distance_to(explorer.position), 0.1, "The camera follows the explorer again.")


func test_imported_models_keep_ground_pivots_and_meter_scale() -> void:
	var heights := {"explorer": 1.8, "dockeroots": 1.1, "reactix": 1.5}
	for model_name in heights:
		var pivot := Forms.load_model(fixture, "res://assets/models/%s.glb" % model_name, Vector3.ZERO)
		var meshes := pivot.find_children("*", "MeshInstance3D", true, false)
		assert_gt(meshes.size(), 0, "%s imports actual mesh geometry." % model_name)
		var min_y := INF
		var max_y := -INF
		for node in meshes:
			var mesh := node as MeshInstance3D
			var bounds := mesh.get_aabb()
			var relative := pivot.global_transform.affine_inverse() * mesh.global_transform
			for corner in range(8):
				var vertex: Vector3 = relative * bounds.get_endpoint(corner)
				min_y = minf(min_y, vertex.y)
				max_y = maxf(max_y, vertex.y)
		assert_almost_eq(min_y, 0.0, 0.025, "%s has its feet at the imported pivot." % model_name)
		assert_almost_eq(max_y - min_y, float(heights[model_name]), 0.04, "%s preserves its meter scale through Blender/glTF/Godot." % model_name)
		gut.p("Imported %s: meshes=%d, bottom=%.4f m, height=%.4f m" % [model_name, meshes.size(), min_y, max_y - min_y])
