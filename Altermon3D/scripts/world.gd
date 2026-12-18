class_name Epitown
extends Node3D

var encounter := Vector3(10, 1.2, -3)
var professor := Vector3(-2.2, 0, -7)
var wild: Node3D
var marker: Node3D
var clock := 0.0
var rng := RandomNumberGenerator.new()

func _ready() -> void:
	rng.seed = 6018
	build_ground()
	build_architecture()
	build_gardens()
	build_encounter()

func build_ground() -> void:
	Forms.box(self, Vector3(0, -0.35, 0), Vector3(39, 0.7, 32), "67896b", true)
	Forms.box(self, Vector3(0, -1.3, 0), Vector3(38.6, 1.2, 31.6), "a26950")
	Forms.box(self, Vector3(0, -2.2, 0), Vector3(37.5, 0.8, 30.5), "765346")
	# Large paths have no separate collision: no seam to catch the capsule.
	Forms.box(self, Vector3(0, 0.012, 3), Vector3(4, 0.022, 24), "dec69e")
	Forms.cylinder(self, Vector3(-3, 0.018, 0), 7, 0.03, "dec69e", -1, 48)
	Forms.box(self, Vector3(5.5, 0.017, 5.4), Vector3(12, 0.028, 2.8), "dec69e")
	Forms.box(self, Vector3(-8, 0.017, -7), Vector3(16, 0.028, 2.6), "dec69e")
	for i in range(10):
		Forms.box(self, Vector3(-1.45, 0.035, 10 - i * 2), Vector3(0.16, 0.04, 0.7), "f3dfb6")
	# Raised garden and a broad continuous ramp (rise 1.2m over 4m).
	Forms.box(self, Vector3(10, 0.5, -3), Vector3(8.5, 1.4, 6), "a87959", true)
	Forms.box(self, Vector3(10, 1.21, -3), Vector3(8.4, 0.02, 5.9), "9aab77")
	Forms.cylinder(self, Vector3(10, 1.23, -3), 2.5, 0.025, "e2c99e", -1, 40)
	var ramp := Node3D.new()
	add_child(ramp)
	ramp.position = Vector3(8.1, 0.5, 2)
	ramp.rotation.x = atan(1.2 / 4.0)
	Forms.box(ramp, Vector3.ZERO, Vector3(3.4, 0.22, 4.3), "dfc89e", true)
	for x in [6.22, 9.98]:
		var rail := Forms.box(self, Vector3(x, 1.1, 2), Vector3(0.12, 0.12, 4.5), "e4cca1")
		rail.rotation.x = atan(1.2 / 4.0)
		for z in [0.2, 3.8]:
			Forms.cylinder(self, Vector3(x, 1.05 - z * 0.27, z), 0.085, 1.2, "685e46", -1, 8)
	# Two garden walls form a meaningful 1.8m passage north of the plaza.
	Forms.box(self, Vector3(-2.5, 0.4, -4.5), Vector3(3.2, 0.8, 0.7), "d2b58f", true)
	Forms.box(self, Vector3(2.5, 0.4, -4.5), Vector3(3.2, 0.8, 0.7), "d2b58f", true)
	for p in [Vector3(-19.2, 0.6, 0), Vector3(19.2, 0.6, 0)]:
		Forms.box(self, p, Vector3(0.45, 1.2, 32), "9f8f68", true)
	for p in [Vector3(0, 0.6, -15.7), Vector3(0, 0.6, 15.7)]:
		Forms.box(self, p, Vector3(38, 1.2, 0.45), "9f8f68", true)
	# A few stones make the platform read as a crafted landscape.
	for i in range(34):
		var angle := TAU * i / 34.0
		Forms.sphere(self, Vector3(cos(angle) * 19.5, -0.8, sin(angle) * 16), Vector3(1.2, 1.1, 0.85), "91755b")

func house(pos: Vector3, scale_factor: float, roof: String) -> void:
	var root := Node3D.new()
	root.position = pos
	root.scale = Vector3.ONE * scale_factor
	add_child(root)
	Forms.cylinder(root, Vector3(0, 1.3, 0), 2.15, 2.6, "eedab2", -1, 8)
	Forms.collider(root, Vector3(0, 1.4, 0), Vector3(3.7, 2.8, 3.7))
	Forms.cylinder(root, Vector3(0, 0.17, 0), 2.23, 0.34, "b8936e", -1, 8)
	Forms.cylinder(root, Vector3(0, 2.65, 0), 2.5, 0.22, "713f37", -1, 8)
	Forms.cylinder(root, Vector3(0, 3.38, 0), 2.58, 1.5, roof, 0.40, 8)
	Forms.cylinder(root, Vector3(0, 4.16, 0), 0.48, 0.22, "f4d49f", -1, 8)
	Forms.box(root, Vector3(-0.2, 0.8, 2.01), Vector3(0.92, 1.6, 0.15), "315d5a")
	Forms.box(root, Vector3(-0.2, 1.15, 2.1), Vector3(0.6, 0.35, 0.08), "80c3b3")
	Forms.sphere(root, Vector3(0.08, 0.8, 2.12), Vector3.ONE * 0.06, "edb65d")
	for x in [-1.32, 1.25]:
		Forms.box(root, Vector3(x, 1.55, 1.76), Vector3(0.65, 0.85, 0.18), "385d59")
		Forms.box(root, Vector3(x, 1.55, 1.87), Vector3(0.43, 0.62, 0.07), "93c9b6")
		Forms.box(root, Vector3(x, 1.07, 1.9), Vector3(0.88, 0.14, 0.32), "ba7353")
	Forms.box(root, Vector3(1, 3.6, -0.5), Vector3(0.55, 1.65, 0.6), "e5c598")
	Forms.box(root, Vector3(1, 4.4, -0.5), Vector3(0.72, 0.18, 0.77), "6b5240")

func build_architecture() -> void:
	house(Vector3(-12, 0, -8.5), 1.08, "b85c43")
	house(Vector3(12, 0, -11), 0.94, "cd7551")
	# Pr Antoine's new workshop: broad glazing, tilted roof, copper circuit mast.
	var lab := Node3D.new()
	lab.position = Vector3(-1.5, 0, -11)
	add_child(lab)
	Forms.box(lab, Vector3(0, 1.7, 0), Vector3(6.2, 3.4, 4.3), "eedbb8", true)
	Forms.box(lab, Vector3(0, 0.25, 0), Vector3(6.5, 0.5, 4.6), "bb916b")
	var roof := PrismMesh.new()
	roof.size = Vector3(7.6, 2.2, 5.4)
	Forms.mesh(lab, roof, Vector3(0, 4.15, 0), "397a74")
	for x in [-2.15, 0, 2.15]:
		Forms.box(lab, Vector3(x, 1.85, 2.2), Vector3(1.35, 1.7, 0.1), "305a58")
		Forms.box(lab, Vector3(x, 1.85, 2.27), Vector3(1.13, 1.45, 0.06), "91c2ac")
		Forms.box(lab, Vector3(x, 1.85, 2.32), Vector3(0.075, 1.45, 0.05), "e7c79a")
	Forms.box(lab, Vector3(0, 0.85, 2.35), Vector3(1.1, 1.7, 0.15), "bb6048")
	Forms.box(lab, Vector3(0, 3.07, 2.3), Vector3(5.6, 0.42, 0.2), "be704d")
	Forms.label(lab, "ATELIER · PR ANTOINE", Vector3(0, 3.09, 2.45), Color("fff0cf"), 27)
	Forms.cylinder(lab, Vector3(2, 5.35, -0.3), 0.10, 2.6, "d4a35e", -1, 8)
	var halo := Forms.ring(lab, Vector3(2, 6.38, -0.3), 0.59, 0.71, "e9b45d")
	halo.rotation_degrees.x = 73
	Forms.sphere(lab, Vector3(2, 6.38, -0.3), Vector3.ONE * 0.24, "85c4ac")
	# A circulating water/energy garden in the village square.
	Forms.cylinder(self, Vector3(-6, 0.3, 0.7), 1.95, 0.6, "c4a57e", -1, 24)
	var body := StaticBody3D.new()
	body.position = Vector3(-6, 0.4, 0.7)
	var col := CollisionShape3D.new()
	var shape := CylinderShape3D.new()
	shape.radius = 1.96
	shape.height = 0.8
	col.shape = shape
	body.add_child(col)
	add_child(body)
	Forms.cylinder(self, Vector3(-6, 0.62, 0.7), 1.70, 0.08, "4d9e98", -1, 32)
	Forms.ring(self, Vector3(-6, 0.65, 0.7), 1.75, 2.0, "efdcac")
	Forms.cylinder(self, Vector3(-6, 1.22, 0.7), 0.5, 1.3, "e0c29a", 0.34, 6)
	Forms.sphere(self, Vector3(-6, 2, 0.7), Vector3(0.56, 0.6, 0.56), "79b7a0")
	var orbit := Forms.ring(self, Vector3(-6, 2, 0.7), 0.83, 0.92, "d0a05b")
	orbit.rotation_degrees = Vector3(45, 0, -20)
	# Small seating, planters, banners and a welcome post.
	for x in [-9.3, -3]:
		Forms.box(self, Vector3(x, 0.47, 3.4), Vector3(1.7, 0.17, 0.6), "855c44", true)
		for dx in [-0.6, 0.6]:
			Forms.box(self, Vector3(x + dx, 0.22, 3.4), Vector3(0.13, 0.44, 0.45), "bfab85")
	for x in [-3.8, 3.8]:
		Forms.cylinder(self, Vector3(x, 1.7, 9), 0.075, 3.4, "7e6750", -1, 8)
		Forms.box(self, Vector3(x + 0.4, 2.72, 9), Vector3(0.78, 1.05, 0.045), "c96d4e")
		Forms.box(self, Vector3(x + 0.4, 2.72, 9.03), Vector3(0.3, 0.32, 0.035), "efd6a5")
	var npc := Forms.load_model(self, "res://assets/models/explorer.glb", professor, 1.05)
	npc.rotation.y = PI
	Forms.label(self, "Pr Antoine", professor + Vector3(0, 2.35, 0), Color("fff1ce"), 30)

func tree(pos: Vector3, size: float, color: String) -> void:
	Forms.cylinder(self, pos + Vector3(0, size * 1.1, 0), 0.21 * size, 2.2 * size, "755647", 0.14 * size, 7)
	Forms.sphere(self, pos + Vector3(0, 2.5 * size, 0), Vector3(1.15, 1.0, 1.0) * size, color)
	Forms.sphere(self, pos + Vector3(-0.65, 2.16, 0.1) * size, Vector3(0.72, 0.7, 0.73) * size, "74a17c")
	Forms.sphere(self, pos + Vector3(0.55, 2.82, 0.1) * size, Vector3(0.67, 0.62, 0.63) * size, "a8b47f")
	Forms.collider(self, pos + Vector3(0, 0.8, 0), Vector3(0.45, 1.6, 0.45) * size)

func build_gardens() -> void:
	for p in [Vector3(-16,0,-12), Vector3(-17,0,-3), Vector3(-14,0,5), Vector3(-11,0,11), Vector3(16,0,6), Vector3(15,0,11), Vector3(17,0,-8), Vector3(5,0,-14)]:
		tree(p, rng.randf_range(0.9, 1.3), "408b7a")
	for i in range(95):
		var x := rng.randf_range(-17.5, 17.5)
		var z := rng.randf_range(-14, 14)
		if absf(x) < 4 or (x > 4 and z < 7) or Vector2(x+6,z-0.7).length() < 6 or z < -5:
			continue
		var p := Vector3(x, 0.12, z)
		Forms.sphere(self, p, Vector3(0.28, 0.19, 0.3), "547d5d")
		if i % 3 == 0:
			Forms.sphere(self, p + Vector3(0.05,0.2,0), Vector3(0.09,0.10,0.09), "f4c573")
	for x in [-3.4, -2.3, 2.3, 3.4]:
		Forms.sphere(self, Vector3(x,0.91,-4.5), Vector3(0.44,0.3,0.27), "438b71")
		Forms.sphere(self, Vector3(x,1.1,-4.5), Vector3.ONE * 0.11, "e99f70")
	# Copper circuit inlays tie the new visual language to the technical universe.
	for x in [11.8, 13.3]:
		Forms.box(self, Vector3(x,1.245,-3), Vector3(0.07,0.018,3.8), "d2a455")
		Forms.cylinder(self, Vector3(x,1.26,-1.2),0.2,0.025,"f2d49a",-1,12)

func build_encounter() -> void:
	wild = Forms.load_model(self, "res://assets/models/reactix.glb", encounter, 0.95)
	wild.rotation.y = 0.55
	marker = Node3D.new()
	marker.position = encounter + Vector3(0, 2.5, 0)
	add_child(marker)
	Forms.label(marker, "REACTIX", Vector3.ZERO, Color("fff2cb"), 30)
	Forms.label(marker, "◇", Vector3(0,0.6,0), Color("f4c16b"), 55)

func _process(delta: float) -> void:
	clock += delta
	if is_instance_valid(wild):
		wild.position.y = encounter.y + sin(clock * 2.4) * 0.035
		wild.rotation.z = sin(clock * 1.2) * 0.025
		marker.position.y = encounter.y + 2.65 + sin(clock * 2) * 0.12
