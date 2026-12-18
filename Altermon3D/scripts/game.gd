extends Node3D

var world: Epitown
var player: Explorer
var camera: VillageCamera
var hud: GameHUD
var companion: Node3D
var arena: Node3D
var fighter: Node3D
var opponent: Node3D
var duel: Duel
var mode := "explore"
var busy := false
var completed := 0
var muted := false
var effects: Array[AudioStreamPlayer] = []
var ambience: AudioStreamPlayer
var fade: ColorRect
var clock := 0.0
var toast_timer := 0.0
var trail: Array[Vector3] = []
var return_position := Vector3.ZERO
var animations := true
var pulse_ring: MeshInstance3D

func _ready() -> void:
	configure_inputs()
	build_environment()
	world = Epitown.new()
	add_child(world)
	camera = VillageCamera.new()
	add_child(camera)
	player = Explorer.new()
	player.position = Vector3(0, 0.05, 8)
	player.camera = camera
	add_child(player)
	camera.target = player
	camera.focus = player.position
	companion = Forms.load_model(self, "res://assets/models/dockeroots.glb", Vector3(-1, 0, 9), 0.75)
	for i in range(9):
		trail.append(player.position + Vector3(0, 0, (9 - i) * 0.18))
	build_arena()
	hud = GameHUD.new()
	add_child(hud)
	hud.action_requested.connect(take_action)
	hud.return_requested.connect(return_to_village)
	hud.resume_requested.connect(close_help)
	setup_audio()
	player.stepped.connect(func(): play_sound("step", -15))
	fade = ColorRect.new()
	fade.color = Color("193c35")
	fade.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	fade.mouse_filter = Control.MOUSE_FILTER_IGNORE
	fade.modulate.a = 0
	hud.root.add_child(fade)
	say("Pr Antoine vous confie Dockeroots.\nAu jardin, Reactix attend de faire votre connaissance.", 8)
	if "--tour" in OS.get_cmdline_user_args():
		var tour: Node = load("res://tests/visual_tour.gd").new()
		add_child(tour)
		tour.call_deferred("run", self)

func build_environment() -> void:
	# Lighting belongs to the game: hiding the village must not extinguish the arena.
	var environment := WorldEnvironment.new()
	var settings := Environment.new()
	settings.background_mode = Environment.BG_COLOR
	settings.background_color = Color("b8d2c8")
	settings.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	settings.ambient_light_color = Color("dde9e1")
	settings.ambient_light_energy = 0.40
	settings.tonemap_mode = Environment.TONE_MAPPER_LINEAR
	environment.environment = settings
	add_child(environment)
	var sun := DirectionalLight3D.new()
	sun.rotation_degrees = Vector3(-52, -34, 0)
	sun.light_color = Color("fff0dc")
	sun.light_energy = 0.65
	sun.shadow_enabled = true
	sun.directional_shadow_max_distance = 75
	sun.directional_shadow_mode = DirectionalLight3D.SHADOW_ORTHOGONAL
	sun.shadow_bias = 0.04
	add_child(sun)

func configure_inputs() -> void:
	var mapping := {"left": [KEY_A, KEY_Q, KEY_LEFT], "right": [KEY_D, KEY_RIGHT], "up": [KEY_W, KEY_Z, KEY_UP], "down": [KEY_S, KEY_DOWN], "run": [KEY_SHIFT], "interact": [KEY_E, KEY_ENTER], "pulse": [KEY_1, KEY_KP_1], "anchor": [KEY_2, KEY_KP_2], "break": [KEY_3, KEY_KP_3], "help": [KEY_F1], "back": [KEY_ESCAPE], "mute": [KEY_M]}
	for action in mapping:
		if InputMap.has_action(action):
			continue
		InputMap.add_action(action, 0.18)
		for key in mapping[action]:
			var event := InputEventKey.new()
			event.keycode = key
			InputMap.action_add_event(action, event)
	for spec in [["left",JOY_AXIS_LEFT_X,-1.0],["right",JOY_AXIS_LEFT_X,1.0],["up",JOY_AXIS_LEFT_Y,-1.0],["down",JOY_AXIS_LEFT_Y,1.0]]:
		var event := InputEventJoypadMotion.new()
		event.axis = spec[1]
		event.axis_value = spec[2]
		InputMap.action_add_event(spec[0],event)
	for spec in [["interact",JOY_BUTTON_A],["run",JOY_BUTTON_X],["back",JOY_BUTTON_B],["help",JOY_BUTTON_START]]:
		var event := InputEventJoypadButton.new()
		event.button_index = spec[1]
		InputMap.action_add_event(spec[0],event)

func setup_audio() -> void:
	for i in range(5):
		var effect := AudioStreamPlayer.new()
		add_child(effect)
		effects.append(effect)
	ambience = AudioStreamPlayer.new()
	var stream: AudioStreamWAV = load("res://assets/audio/garden.wav").duplicate()
	stream.loop_mode = AudioStreamWAV.LOOP_FORWARD
	stream.loop_end = stream.data.size() / 2
	ambience.stream = stream
	ambience.volume_db = -9
	add_child(ambience)
	ambience.play()

func play_sound(id: String, volume: float = -6) -> void:
	if muted:
		return
	for effect in effects:
		if not effect.playing:
			effect.stream = load("res://assets/audio/%s.wav" % id)
			effect.volume_db = volume
			effect.play()
			return

func build_arena() -> void:
	arena = Node3D.new()
	add_child(arena)
	Forms.cylinder(arena, Vector3(60, -0.38, 0), 10.5, 0.7, "709478", -1, 64)
	Forms.cylinder(arena, Vector3(60, -0.06, 0), 6.4, 0.13, "dec59b", -1, 64)
	Forms.ring(arena, Vector3(60, 0.04, 0), 6.15, 6.30, "f2dcb0")
	for i in range(12):
		var a := TAU * i / 12.0
		var rune := Forms.box(arena, Vector3(60 + cos(a) * 5.8, 0.025, sin(a) * 5.8), Vector3(0.15, 0.035, 0.48), "bda27d")
		rune.rotation.y = -a
	for x in [53.0,67.0]:
		Forms.cylinder(arena,Vector3(x,0.6,-3.8),0.9,1.2,"b99c74",-1,10)
		Forms.sphere(arena,Vector3(x,1.35,-3.8),Vector3(1.05,0.6,0.9),"438b78")
	fighter = Forms.load_model(arena,"res://assets/models/dockeroots.glb",Vector3(57.3,0.07,1),1.8)
	fighter.rotation.y = deg_to_rad(-115)
	opponent = Forms.load_model(arena,"res://assets/models/reactix.glb",Vector3(62.5,0.07,-0.7),1.55)
	opponent.rotation.y = deg_to_rad(120)
	pulse_ring = Forms.ring(arena,Vector3(57.3,0.12,1),0.7,0.82,"94cbb1")
	pulse_ring.visible = false
	arena.hide()

func _process(delta: float) -> void:
	clock += delta
	if toast_timer > 0:
		toast_timer -= delta
		if toast_timer <= 0:
			hud.toast.text = ""
	if mode == "explore":
		var nearby := player.position.distance_to(world.encounter) < 2.4
		var near_prof := player.position.distance_to(world.professor) < 2.2
		hud.prompt.text = "E  ·  Rencontrer Reactix" if nearby else ("E  ·  Parler au Pr Antoine" if near_prof else "")
		if player.position.distance_to(trail[-1]) > 0.18:
			trail.append(player.position)
			if trail.size() > 9:
				trail.pop_front()
		var movement := trail[0] - companion.position
		companion.position = companion.position.lerp(trail[0], 1.0 - exp(-9 * delta))
		if Vector2(movement.x,movement.z).length() > 0.05:
			companion.rotation.y = lerp_angle(companion.rotation.y, atan2(-movement.x,-movement.z), 1.0 - exp(-10*delta))
		companion.rotation.z = sin(clock * 7) * 0.025 if movement.length() > 0.05 else 0
		world.wild.rotation.y = lerp_angle(world.wild.rotation.y, atan2(world.wild.position.x-player.position.x, world.wild.position.z-player.position.z), 1.0-exp(-2*delta))
	elif mode == "battle" and not busy:
		fighter.position.y = 0.07 + sin(clock * 2.3) * 0.035
		opponent.position.y = 0.07 + sin(clock * 3.1) * 0.045
		var head := opponent.find_child("Head",true,false) as Node3D
		if head:
			head.rotation.z = sin(clock * 2) * 0.035

func _unhandled_input(event: InputEvent) -> void:
	if event.is_action_pressed("mute"):
		muted = not muted
		ambience.stream_paused = muted
		for effect in effects:
			if muted:
				effect.stop()
		hud.sound_label.text = "F1 aide     ·     M son " + ("coupé" if muted else "activé")
	if event.is_action_pressed("help") or (mode == "explore" and event.is_action_pressed("back")):
		hud.help_panel.visible = not hud.help_panel.visible
		player.active = not hud.help_panel.visible and mode == "explore"
		return
	if hud.help_panel.visible:
		if event.is_action_pressed("back"):
			close_help()
		return
	if mode == "explore" and event.is_action_pressed("interact"):
		if player.position.distance_to(world.encounter) < 2.4:
			begin_battle()
		elif player.position.distance_to(world.professor) < 2.2:
			play_sound("hello")
			say("Pr Antoine : « Une compétence grandit quand on l'essaie.\nObserve Reactix : son intention te donnera une longueur d'avance. »", 8)
	elif mode == "battle" and not busy:
		for action in ["pulse","anchor","break"]:
			if event.is_action_pressed(action):
				take_action(action)
		if event.is_action_pressed("back"):
			return_to_village()
	elif mode == "result" and (event.is_action_pressed("interact") or event.is_action_pressed("back")):
		return_to_village()

func close_help() -> void:
	hud.help_panel.hide()
	player.active = mode == "explore"

func say(message: String, seconds: float = 5) -> void:
	hud.toast.text = message
	toast_timer = seconds

func fade_to(alpha: float) -> void:
	if not animations:
		fade.modulate.a = alpha
		return
	var tween := create_tween()
	tween.tween_property(fade,"modulate:a",alpha,0.2)
	await tween.finished

func begin_battle() -> void:
	if mode != "explore" or hud.help_panel.visible:
		return
	mode = "transition"
	player.active = false
	player.velocity = Vector3.ZERO
	return_position = player.position
	await fade_to(1)
	world.hide()
	player.hide()
	companion.hide()
	arena.show()
	duel = Duel.new()
	fighter.position = Vector3(57.3,0.07,1)
	opponent.position = Vector3(62.5,0.07,-0.7)
	fighter.scale = Vector3.ONE * 1.8
	opponent.scale = Vector3.ONE * 1.55
	camera.battle = true
	camera.focus = camera.battle_center
	camera.size = 15
	hud.exploration.hide()
	hud.fight.show()
	hud.result_panel.hide()
	hud.update_battle(duel)
	hud.log_label.text = "Observez l'intention, puis choisissez votre réponse."
	mode = "battle"
	busy = false
	play_sound("hello")
	await fade_to(0)
	if mode == "battle":
		hud.buttons.pulse.grab_focus()

func take_action(action: String) -> void:
	if mode != "battle" or busy or hud.help_panel.visible or not duel.can_play(action):
		return
	busy = true
	hud.update_battle(duel,true)
	var result := duel.play(action)
	var origin := fighter.position
	play_sound(action)
	if animations:
		pulse_ring.visible = action == "anchor"
		var lunge := create_tween()
		lunge.tween_property(fighter,"position",origin+Vector3(0.4 if action == "anchor" else 1.5,0.15,0),0.16).set_trans(Tween.TRANS_QUAD)
		lunge.tween_property(fighter,"position",origin,0.18)
		await lunge.finished
		var recoil := create_tween()
		recoil.tween_property(opponent,"position:x",62.78,0.07)
		recoil.tween_property(opponent,"position:x",62.5,0.12)
		await recoil.finished
		hud.health_b.value = duel.enemy_hp
		if result.received > 0:
			play_sound("hit")
			var riposte := create_tween()
			riposte.tween_property(opponent,"position:x",61.5,0.13)
			riposte.parallel().tween_property(fighter,"rotation:z",-0.12,0.13)
			riposte.tween_property(opponent,"position:x",62.5,0.15)
			riposte.parallel().tween_property(fighter,"rotation:z",0.0,0.15)
			await riposte.finished
	pulse_ring.hide()
	hud.log_label.text = "%d infligés · %d reçus%s" % [result.dealt,result.received," · intention interrompue !" if result.interrupted else ""]
	busy = false
	hud.update_battle(duel)
	if not duel.outcome.is_empty():
		mode = "result"
		if duel.outcome == "win":
			completed += 1
			play_sound("win")
		hud.show_result(duel.outcome,duel.turn)

func return_to_village() -> void:
	if mode not in ["battle","result"] or busy or hud.help_panel.visible:
		return
	var outcome := duel.outcome
	mode = "transition"
	await fade_to(1)
	arena.hide()
	world.show()
	player.show()
	companion.show()
	player.position = Vector3(0,0.1,7)
	player.velocity = Vector3.ZERO
	player.drive_vector = Vector3.ZERO
	companion.position = Vector3(-0.8,0,8)
	trail.clear()
	for i in range(9):
		trail.append(player.position + Vector3(0,0,(9-i)*0.18))
	camera.battle = false
	camera.focus = player.position
	camera.size = camera.zoom
	hud.fight.hide()
	hud.result_panel.hide()
	hud.exploration.show()
	hud.quest.text = "Retrouvez Reactix pour rejouer.\nRencontres réussies : %d" % completed
	mode = "explore"
	player.active = not hud.help_panel.visible
	var message := "De retour à Épitown. Votre équipe a retrouvé toute son énergie."
	if outcome == "win":
		message = "Pr Antoine : « Vous avez trouvé votre rythme.\nVoyez ce qui change avec une autre approche. »"
	say(message,6)
	await fade_to(0)
