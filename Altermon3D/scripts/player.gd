class_name Explorer
extends CharacterBody3D

var visual: Node3D
var camera: Camera3D
var active := true
var drive_override := false
var drive_vector := Vector3.ZERO
var gait := 0.0
var distance_walked := 0.0
var step_clock := 0.0
var stride_blend := 0.0
var limbs: Array[Node3D] = []
var limb_rest: Array[Transform3D] = []
var limb_phase: Array[float] = []
signal stepped

func _ready() -> void:
	name = "Explorer"
	floor_snap_length = 0.45
	floor_max_angle = deg_to_rad(48)
	floor_stop_on_slope = true
	safe_margin = 0.025
	max_slides = 6
	var capsule := CapsuleShape3D.new()
	capsule.radius = 0.30
	capsule.height = 1.6
	var collision := CollisionShape3D.new()
	collision.shape = capsule
	collision.position.y = 0.8
	add_child(collision)
	visual = Forms.load_model(self, "res://assets/models/explorer.glb", Vector3.ZERO)
	# Keep the imported pivots, rotations and scales; swing relative to each pose.
	var swings := {"LegFL": 1.0, "LegFR": -1.0, "ArmL": -0.55, "ArmR": 0.55}
	for limb_name in swings:
		var limb := visual.find_child(limb_name, true, false) as Node3D
		if limb:
			limbs.append(limb)
			limb_rest.append(limb.transform)
			limb_phase.append(swings[limb_name])

func _physics_process(delta: float) -> void:
	var direction := Vector3.ZERO
	if active:
		if drive_override:
			direction = drive_vector.limit_length()
		else:
			var axis := Input.get_vector("left", "right", "up", "down")
			var side := camera.global_basis.x
			var forward := camera.global_basis.z
			side.y = 0
			forward.y = 0
			direction = (side.normalized() * axis.x + forward.normalized() * axis.y).limit_length()
	var speed := 5.8 if Input.is_action_pressed("run") else 3.7
	var acceleration := 26.0 if direction.length() > 0.05 else 34.0
	velocity.x = move_toward(velocity.x, direction.x * speed, acceleration * delta)
	velocity.z = move_toward(velocity.z, direction.z * speed, acceleration * delta)
	if not is_on_floor():
		velocity.y -= 22.0 * delta
	else:
		velocity.y = -0.5
	var previous := position
	move_and_slide()
	var travel := Vector2(position.x - previous.x, position.z - previous.z).length()
	distance_walked += travel
	# One complete stride spans two 0.95 m footsteps, measured after collision.
	gait += travel * TAU / 1.9
	animate_stride(travel, delta)
	if travel > 0.002:
		visual.rotation.y = lerp_angle(visual.rotation.y, atan2(-direction.x, -direction.z), 1.0 - exp(-14.0 * delta))
		visual.position.y = abs(sin(gait)) * 0.055
		visual.rotation.z = sin(gait) * 0.035
		step_clock += travel
		if step_clock > 0.95:
			step_clock = 0
			stepped.emit()
	else:
		visual.position.y = lerpf(visual.position.y, 0.0, 0.25)
		visual.rotation.z = lerpf(visual.rotation.z, 0.0, 0.25)
	if position.y < -5:
		position = Vector3(0, 0.1, 7)
		velocity = Vector3.ZERO

func animate_stride(travel: float, delta: float) -> void:
	var moving := clampf(travel / maxf(delta * 3.7, 0.001), 0.0, 1.0) if travel > 0.002 else 0.0
	stride_blend = lerpf(stride_blend, moving, 1.0 - exp(-14.0 * delta))
	var swing := sin(gait) * 0.42 * stride_blend
	for i in limbs.size():
		var pose := limb_rest[i]
		pose.basis = pose.basis * Basis(Vector3.RIGHT, swing * limb_phase[i])
		limbs[i].transform = pose
