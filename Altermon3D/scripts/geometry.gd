class_name Forms
extends RefCounted

static var palette: Dictionary = {}

static func mat(hex: String, roughness: float = 0.85) -> StandardMaterial3D:
	if palette.has(hex):
		return palette[hex]
	var m := StandardMaterial3D.new()
	m.albedo_color = Color(hex)
	m.roughness = roughness
	palette[hex] = m
	return m

static func mesh(parent: Node3D, shape: Mesh, pos: Vector3, color: String) -> MeshInstance3D:
	var node := MeshInstance3D.new()
	node.mesh = shape
	node.material_override = mat(color)
	node.position = pos
	parent.add_child(node)
	return node

static func box(parent: Node3D, pos: Vector3, size: Vector3, color: String, solid: bool = false) -> MeshInstance3D:
	var shape := BoxMesh.new()
	shape.size = size
	var node := mesh(parent, shape, pos, color)
	if solid:
		collider(parent, pos, size)
	return node

static func collider(parent: Node3D, pos: Vector3, size: Vector3) -> StaticBody3D:
	var body := StaticBody3D.new()
	body.position = pos
	var col := CollisionShape3D.new()
	var shape := BoxShape3D.new()
	shape.size = size
	col.shape = shape
	body.add_child(col)
	parent.add_child(body)
	return body

static func cylinder(parent: Node3D, pos: Vector3, radius: float, height: float, color: String, top: float = -1.0, sides: int = 16) -> MeshInstance3D:
	var shape := CylinderMesh.new()
	shape.bottom_radius = radius
	shape.top_radius = radius if top < 0.0 else top
	shape.height = height
	shape.radial_segments = sides
	return mesh(parent, shape, pos, color)

static func sphere(parent: Node3D, pos: Vector3, size: Vector3, color: String) -> MeshInstance3D:
	var shape := SphereMesh.new()
	shape.height = 2.0
	shape.radius = 1.0
	shape.radial_segments = 12
	shape.rings = 6
	var node := mesh(parent, shape, pos, color)
	node.scale = size
	return node

static func ring(parent: Node3D, pos: Vector3, inner: float, outer: float, color: String) -> MeshInstance3D:
	var shape := TorusMesh.new()
	shape.inner_radius = inner
	shape.outer_radius = outer
	shape.rings = 32
	shape.ring_segments = 8
	return mesh(parent, shape, pos, color)

static func label(parent: Node3D, title: String, pos: Vector3, color: Color = Color("fff1d0"), size: int = 40) -> Label3D:
	var node := Label3D.new()
	node.text = title
	node.font_size = size
	node.pixel_size = 0.009
	node.position = pos
	node.modulate = color
	node.outline_modulate = Color("27423b")
	node.outline_size = 7
	node.billboard = BaseMaterial3D.BILLBOARD_ENABLED
	parent.add_child(node)
	return node

static func load_model(parent: Node3D, path: String, pos: Vector3, size: float = 1.0) -> Node3D:
	var pivot := Node3D.new()
	pivot.position = pos
	pivot.scale = Vector3.ONE * size
	parent.add_child(pivot)
	var model: Node3D = load(path).instantiate()
	# Blender -Y exports to glTF +Z; game actors use Godot forward (-Z).
	model.rotation.y = PI
	pivot.add_child(model)
	return pivot
