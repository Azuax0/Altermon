class_name Duel
extends RefCounted
## Deterministic rules, independent from rendering, audio and timing.
const MAX_PLAYER := 40
const MAX_ENEMY := 42
const MAX_MOMENTUM := 3
const INTENTS := [
	{"name": "Étincelle", "damage": 5, "hint": "Une attaque légère. Profitez-en pour préparer votre élan."},
	{"name": "Surcharge", "damage": 14, "hint": "Une attaque puissante. Ancrez-vous ou interrompez-la."},
	{"name": "Reprise", "damage": 3, "hint": "Reactix reprend son souffle. C'est le moment d'agir."}
]
var player_hp := MAX_PLAYER
var enemy_hp := MAX_ENEMY
var momentum := 0
var turn := 0
var outcome := ""

func intent() -> Dictionary:
	return INTENTS[turn % INTENTS.size()]

func can_play(action: String) -> bool:
	return outcome.is_empty() and action in ["pulse", "anchor", "break"] and (action != "break" or momentum >= 2)

func preview(action: String) -> Dictionary:
	var damage := 8
	var incoming := int(intent().damage)
	if action == "anchor":
		damage = 2
		incoming = maxi(0, incoming - 8)
	elif action == "break":
		damage = 12
		incoming = 0
	if damage >= enemy_hp:
		incoming = 0
	return {"dealt": mini(enemy_hp, damage), "received": incoming, "allowed": can_play(action)}

func play(action: String) -> Dictionary:
	if not can_play(action):
		return {"ok": false}
	var forecast := preview(action)
	var previous_intent := intent().duplicate()
	momentum = momentum - 2 if action == "break" else mini(MAX_MOMENTUM, momentum + 1)
	enemy_hp = maxi(0, enemy_hp - int(forecast.dealt))
	player_hp = maxi(0, player_hp - int(forecast.received))
	turn += 1
	if enemy_hp == 0:
		outcome = "win"
	elif player_hp == 0:
		outcome = "loss"
	return {"ok": true, "action": action, "dealt": forecast.dealt, "received": forecast.received, "interrupted": action == "break", "intent": previous_intent, "outcome": outcome}
