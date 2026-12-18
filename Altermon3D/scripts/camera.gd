class_name VillageCamera
extends Camera3D

var target: Node3D
var focus := Vector3(0, 0, 3)
var battle := false
var zoom := 23.0
var battle_center := Vector3(60, 0, 0)

func _ready() -> void:
	projection = Camera3D.PROJECTION_ORTHOGONAL
	size = zoom
	near = 0.1
	far = 180
	current = true
	position = focus + Vector3(12, 20, 23)
	look_at(focus)

func _process(delta: float) -> void:
	if target == null:
		return
	var desired := battle_center if battle else Vector3(clampf(target.position.x, -10, 10), target.position.y * 0.5, clampf(target.position.z, -8, 8))
	var smoothing := 1.0 - exp(-5.5 * delta)
	focus = focus.lerp(desired, smoothing)
	var offset := Vector3(2, 12, 23) if battle else Vector3(12, 20, 23)
	position = focus + offset
	look_at(focus + Vector3(0, 0.3, 0))
	size = lerpf(size, 15.0 if battle else zoom, smoothing)

func _unhandled_input(event: InputEvent) -> void:
	if event is InputEventMouseButton and event.pressed and not battle:
		if event.button_index == MOUSE_BUTTON_WHEEL_UP:
			zoom = clampf(zoom - 1.5, 18, 29)
		elif event.button_index == MOUSE_BUTTON_WHEEL_DOWN:
			zoom = clampf(zoom + 1.5, 18, 29)
