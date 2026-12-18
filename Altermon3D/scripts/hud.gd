class_name GameHUD
extends CanvasLayer

signal action_requested(action: String)
signal return_requested
signal resume_requested

const INK := Color("23463e")
const CREAM := Color("f5e8cb")
const GOLD := Color("eec785")
var root: Control
var exploration: Control
var fight: Control
var prompt: Label
var quest: Label
var toast: Label
var health_a: ProgressBar
var health_b: ProgressBar
var value_a: Label
var value_b: Label
var intent_label: Label
var hint: Label
var log_label: Label
var momentum_label: Label
var buttons: Dictionary = {}
var result_panel: PanelContainer
var result_title: Label
var result_text: Label
var help_panel: PanelContainer
var sound_label: Label
var result_button: Button

func style(color: Color, radius: int = 16, border: Color = Color.TRANSPARENT) -> StyleBoxFlat:
	var s := StyleBoxFlat.new()
	s.bg_color = color
	s.set_corner_radius_all(radius)
	s.content_margin_left = 22
	s.content_margin_right = 22
	s.content_margin_top = 16
	s.content_margin_bottom = 16
	if border.a > 0:
		s.set_border_width_all(1)
		s.border_color = border
	return s

func text_node(parent: Node, text: String, size: int, color: Color = CREAM) -> Label:
	var label := Label.new()
	label.text = text
	label.add_theme_font_size_override("font_size", size)
	label.add_theme_color_override("font_color", color)
	parent.add_child(label)
	return label

func card(parent: Node, left: float, top: float, right: float, bottom: float, color: Color = Color("24483feF")) -> PanelContainer:
	var panel := PanelContainer.new()
	parent.add_child(panel)
	panel.offset_left = left
	panel.offset_top = top
	panel.offset_right = right
	panel.offset_bottom = bottom
	panel.add_theme_stylebox_override("panel", style(color))
	return panel

func stack(parent: Node, gap: int = 6) -> VBoxContainer:
	var v := VBoxContainer.new()
	v.add_theme_constant_override("separation", gap)
	parent.add_child(v)
	return v

func button(parent: Node, text: String, callback: Callable) -> Button:
	var b := Button.new()
	b.text = text
	b.custom_minimum_size = Vector2(160, 52)
	b.mouse_default_cursor_shape = Control.CURSOR_POINTING_HAND
	b.add_theme_font_size_override("font_size", 19)
	b.add_theme_color_override("font_color", INK)
	b.add_theme_color_override("font_hover_color", INK)
	b.add_theme_color_override("font_focus_color", INK)
	b.add_theme_color_override("font_pressed_color", INK)
	b.add_theme_color_override("font_hover_pressed_color", INK)
	b.add_theme_color_override("font_disabled_color", Color("99a69a"))
	b.add_theme_stylebox_override("normal", style(CREAM, 12))
	b.add_theme_stylebox_override("hover", style(GOLD, 12))
	b.add_theme_stylebox_override("pressed", style(Color("b8d4b6"), 12))
	b.add_theme_stylebox_override("disabled", style(Color("3b5a50"), 12))
	b.add_theme_stylebox_override("focus", style(Color.TRANSPARENT, 12, GOLD))
	parent.add_child(b)
	b.pressed.connect(callback)
	return b

func _ready() -> void:
	root = Control.new()
	root.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	root.mouse_filter = Control.MOUSE_FILTER_IGNORE
	add_child(root)
	exploration = Control.new()
	exploration.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	exploration.mouse_filter = Control.MOUSE_FILTER_IGNORE
	root.add_child(exploration)
	var place := stack(card(exploration, 30, 28, 350, 164))
	text_node(place, "A L T E R M O N    /    3 D", 16, GOLD)
	text_node(place, "Épitown", 38)
	text_node(place, "Le jardin des possibles", 16, Color("bad0b4"))
	var objective := card(exploration, -380, 28, -30, 146)
	objective.anchor_left = 1
	objective.anchor_right = 1
	var tasks := stack(objective)
	text_node(tasks, "01  /  PREMIÈRE RENCONTRE", 15, GOLD)
	quest = text_node(tasks, "Rejoignez Reactix\ndans le jardin surélevé.", 20)
	var controls := card(exploration, 30, -112, 455, -28)
	controls.anchor_top = 1
	controls.anchor_bottom = 1
	var keys := stack(controls, 2)
	text_node(keys, "ZQSD / WASD / flèches    ·    marcher", 16)
	text_node(keys, "Maj courir   ·   E interagir   ·   molette zoom", 15, Color("bad0b4"))
	var tip := card(exploration, -342, -82, -30, -28)
	tip.anchor_left = 1
	tip.anchor_right = 1
	tip.anchor_top = 1
	tip.anchor_bottom = 1
	sound_label = text_node(tip, "F1 aide     ·     M son activé", 16)
	prompt = text_node(exploration, "", 23)
	prompt.set_anchors_and_offsets_preset(Control.PRESET_CENTER_BOTTOM)
	prompt.offset_left = -350
	prompt.offset_right = 350
	prompt.offset_top = -172
	prompt.offset_bottom = -126
	prompt.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	prompt.add_theme_color_override("font_shadow_color", INK)
	prompt.add_theme_constant_override("shadow_outline_size", 8)
	toast = text_node(exploration, "", 19)
	toast.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	toast.set_anchors_and_offsets_preset(Control.PRESET_CENTER_TOP)
	toast.offset_left = -400
	toast.offset_right = 400
	toast.offset_top = 190
	toast.offset_bottom = 255
	toast.add_theme_color_override("font_shadow_color", INK)
	toast.add_theme_constant_override("shadow_outline_size", 8)
	build_battle()
	build_result()
	build_help()

func health_card(left: float, title: String, subtitle: String, max_value: int) -> Array:
	var box := stack(card(fight, left, 28, left + 334, 169), 5)
	text_node(box, subtitle, 14, GOLD)
	var row := HBoxContainer.new()
	box.add_child(row)
	var name_label := text_node(row, title, 28)
	name_label.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	var number := text_node(row, str(max_value), 21)
	var bar := ProgressBar.new()
	bar.max_value = max_value
	bar.value = max_value
	bar.show_percentage = false
	bar.custom_minimum_size.y = 11
	bar.add_theme_stylebox_override("background", style(Color("17362f"), 6))
	bar.add_theme_stylebox_override("fill", style(Color("9bcdb3"), 6))
	box.add_child(bar)
	return [bar, number]

func build_battle() -> void:
	fight = Control.new()
	fight.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	fight.mouse_filter = Control.MOUSE_FILTER_IGNORE
	root.add_child(fight)
	var a := health_card(30, "Dockeroots", "VOTRE PARTENAIRE · PLANTE", Duel.MAX_PLAYER)
	health_a = a[0]
	value_a = a[1]
	var b := health_card(1076, "Reactix", "RENCONTRE AMICALE · FEU", Duel.MAX_ENEMY)
	health_b = b[0]
	value_b = b[1]
	var forecast := stack(card(fight, 437, 28, 1003, 157), 4)
	text_node(forecast, "PROCHAINE INTENTION DE REACTIX", 14, GOLD)
	intent_label = text_node(forecast, "", 25)
	hint = text_node(forecast, "", 15, Color("cbd7b9"))
	hint.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
	var bottom := card(fight, 30, -249, -30, -28)
	bottom.anchor_right = 1
	bottom.anchor_top = 1
	bottom.anchor_bottom = 1
	var column := stack(bottom, 10)
	var header := HBoxContainer.new()
	column.add_child(header)
	momentum_label = text_node(header, "", 20, GOLD)
	momentum_label.custom_minimum_size.x = 335
	log_label = text_node(header, "", 17)
	log_label.size_flags_horizontal = Control.SIZE_EXPAND_FILL
	log_label.horizontal_alignment = HORIZONTAL_ALIGNMENT_RIGHT
	var actions := HBoxContainer.new()
	actions.add_theme_constant_override("separation", 14)
	column.add_child(actions)
	for id in ["pulse", "anchor", "break"]:
		var item := button(actions, "", func(): action_requested.emit(id))
		item.size_flags_horizontal = Control.SIZE_EXPAND_FILL
		item.custom_minimum_size.y = 104
		buttons[id] = item
	text_node(column, "L'intention est certaine. Les dégâts affichés tiennent compte de votre choix.     ·     Échap : retour au village", 14, Color("bad0b4"))
	fight.hide()

func build_result() -> void:
	result_panel = card(root, -285, -158, 285, 158, Color("21473ffb"))
	result_panel.set_anchors_preset(Control.PRESET_CENTER)
	var column := stack(result_panel, 16)
	text_node(column, "ÉPITOWN  /  CARNET DE RENCONTRE", 14, GOLD)
	result_title = text_node(column, "", 34)
	result_text = text_node(column, "", 19)
	result_text.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
	result_text.custom_minimum_size.y = 80
	result_button = button(column, "Retour au village   →", func(): return_requested.emit())
	result_panel.hide()

func build_help() -> void:
	help_panel = card(root, -340, -280, 340, 280, Color("21473ffc"))
	help_panel.set_anchors_preset(Control.PRESET_CENTER)
	var column := stack(help_panel, 14)
	text_node(column, "BIENVENUE À ÉPITOWN", 15, GOLD)
	text_node(column, "Une compétence prend vie.", 31)
	var copy := text_node(column, "Ici, les compétences techniques sont des Altermon. Avec Dockeroots, faites vos premiers pas et rencontrez Reactix dans le jardin surélevé.\n\nZQSD / WASD / flèches : se déplacer\nMaj : courir · E / Entrée : interagir · molette : zoom\nManette : stick gauche · A : interagir · X : courir\n\nEn duel : 1 Impulsion · 2 Ancrage · 3 Rupture\nImpulsion et Ancrage créent 1 élan. Rupture en dépense 2 pour annuler l'attaque annoncée.\n\nM : couper le son · F1 / Échap : fermer cette aide", 19)
	copy.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
	button(column, "C'est parti   →", func(): resume_requested.emit())
	help_panel.hide()

func update_battle(duel: Duel, busy: bool = false) -> void:
	health_a.value = duel.player_hp
	health_b.value = duel.enemy_hp
	value_a.text = "%d / %d" % [duel.player_hp, Duel.MAX_PLAYER]
	value_b.text = "%d / %d" % [duel.enemy_hp, Duel.MAX_ENEMY]
	intent_label.text = "%s  ·  %d dégâts" % [duel.intent().name, duel.intent().damage]
	hint.text = duel.intent().hint
	momentum_label.text = "ÉLAN  " + "● ".repeat(duel.momentum) + "○ ".repeat(Duel.MAX_MOMENTUM - duel.momentum)
	var names := {"pulse": "1   IMPULSION", "anchor": "2   ANCRAGE", "break": "3   RUPTURE"}
	for id in buttons:
		var p := duel.preview(id)
		var extra := "Coût : 2 élan · interrompt" if id == "break" else "+1 élan" + (" · bloque 8 dégâts" if id == "anchor" else "")
		buttons[id].text = "%s\n%d infligés  /  %d reçus\n%s" % [names[id], p.dealt, p.received, extra]
		buttons[id].disabled = busy or not duel.can_play(id)

func show_result(outcome: String, turns: int) -> void:
	result_title.text = "Le courant est passé." if outcome == "win" else "Une nouvelle piste à essayer."
	result_text.text = ("Reactix est apaisé en %d tours. Dockeroots et vous commencez à vous comprendre.\nLe jardin vous attend pour un autre essai." % turns) if outcome == "win" else "Dockeroots a besoin de souffler. Pr Antoine vous remet sur pied.\nEssayez de garder Rupture pour la Surcharge."
	result_panel.show()
	result_button.grab_focus()
