extends Node3D

var player: CharacterBody3D
var enemy: Node3D
var enemy_hp := 100
var player_hp := 100
var yaw := 0.0
var pitch := -0.25
var move_vec := Vector2.ZERO
var attack_cooldown := 0.0
var status_label: Label
var hp_label: Label
var touch_attack := false

func _ready() -> void:
	_build_world()
	_build_player()
	_build_enemy()
	_build_ui()
	Input.mouse_mode = Input.MOUSE_MODE_CAPTURED if not OS.has_feature("mobile") else Input.MOUSE_MODE_VISIBLE

func _build_world() -> void:
	var world_env := WorldEnvironment.new()
	var env := Environment.new()
	env.background_mode = Environment.BG_SKY
	env.sky = Sky.new()
	env.sky.sky_material = ProceduralSkyMaterial.new()
	env.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	env.ambient_light_color = Color(0.35, 0.38, 0.55)
	env.ambient_light_energy = 0.7
	world_env.environment = env
	add_child(world_env)
	var sun := DirectionalLight3D.new()
	sun.rotation_degrees = Vector3(-48, -30, 0)
	sun.light_energy = 1.4
	add_child(sun)
	var floor := MeshInstance3D.new()
	var plane := PlaneMesh.new()
	plane.size = Vector2(90, 90)
	floor.mesh = plane
	var mat := StandardMaterial3D.new()
	mat.albedo_color = Color(0.12, 0.15, 0.23)
	mat.roughness = 0.9
	floor.material_override = mat
	add_child(floor)
	for i in range(18):
		var angle := TAU * float(i) / 18.0
		var pillar := MeshInstance3D.new()
		var mesh := CylinderMesh.new()
		mesh.top_radius = 0.65
		mesh.bottom_radius = 0.85
		mesh.height = 4.0
		pillar.mesh = mesh
		pillar.position = Vector3(cos(angle) * 13.0, 2.0, sin(angle) * 13.0)
		var pm := StandardMaterial3D.new()
		pm.albedo_color = Color(0.18, 0.20, 0.31)
		pm.metallic = 0.35
		pillar.material_override = pm
		add_child(pillar)

func _build_player() -> void:
	player = CharacterBody3D.new()
	player.position = Vector3(0, 1, 5)
	var body := MeshInstance3D.new()
	var capsule := CapsuleMesh.new()
	capsule.radius = 0.48
	capsule.height = 1.9
	body.mesh = capsule
	var material := StandardMaterial3D.new()
	material.albedo_color = Color(0.25, 0.55, 0.95)
	material.metallic = 0.25
	body.material_override = material
	player.add_child(body)
	var collision := CollisionShape3D.new()
	var shape := CapsuleShape3D.new()
	shape.radius = 0.48
	shape.height = 1.9
	collision.shape = shape
	player.add_child(collision)
	add_child(player)
	var cam := Camera3D.new()
	cam.name = "Camera3D"
	cam.position = Vector3(0, 4.0, 7.5)
	cam.rotation_degrees.x = -17
	cam.current = true
	player.add_child(cam)

func _build_enemy() -> void:
	enemy = Node3D.new()
	enemy.position = Vector3(0, 0, -3)
	var body := MeshInstance3D.new()
	var mesh := CapsuleMesh.new()
	mesh.radius = 0.62
	mesh.height = 2.1
	body.mesh = mesh
	var mat := StandardMaterial3D.new()
	mat.albedo_color = Color(0.72, 0.16, 0.25)
	mat.emission_enabled = true
	mat.emission = Color(0.25, 0.02, 0.04)
	body.material_override = mat
	enemy.add_child(body)
	add_child(enemy)

func _build_ui() -> void:
	var layer := CanvasLayer.new()
	add_child(layer)
	var panel := PanelContainer.new()
	panel.position = Vector2(22, 18)
	panel.custom_minimum_size = Vector2(280, 100)
	layer.add_child(panel)
	var box := VBoxContainer.new()
	panel.add_child(box)
	var title := Label.new()
	title.text = "ETERNITY  •  AWAKENING"
	title.add_theme_font_size_override("font_size", 22)
	box.add_child(title)
	hp_label = Label.new()
	box.add_child(hp_label)
	status_label = Label.new()
	box.add_child(status_label)
	var hint := Label.new()
	hint.text = "WASD — движение  •  Space — прыжок  •  ЛКМ — удар"
	box.add_child(hint)
	if OS.has_feature("mobile"):
		var attack := Button.new()
		attack.text = "АТАКА"
		attack.position = Vector2(-150, -110)
		attack.anchor_left = 1.0
		attack.anchor_right = 1.0
		attack.anchor_top = 1.0
		attack.anchor_bottom = 1.0
		attack.custom_minimum_size = Vector2(130, 76)
		attack.button_down.connect(func(): touch_attack = true)
		attack.button_up.connect(func(): touch_attack = false)
		layer.add_child(attack)
		var jump := Button.new()
		jump.text = "ПРЫЖОК"
		jump.position = Vector2(20, -110)
		jump.anchor_top = 1.0
		jump.anchor_bottom = 1.0
		jump.custom_minimum_size = Vector2(130, 76)
		jump.pressed.connect(_jump)
		layer.add_child(jump)

func _unhandled_input(event: InputEvent) -> void:
	if event is InputEventMouseMotion and Input.mouse_mode == Input.MOUSE_MODE_CAPTURED:
		yaw -= event.relative.x * 0.003
		player.rotation.y = yaw
	if event is InputEventKey and event.pressed and event.keycode == KEY_ESCAPE:
		Input.mouse_mode = Input.MOUSE_MODE_VISIBLE
	if event is InputEventMouseButton and event.pressed and event.button_index == MOUSE_BUTTON_LEFT:
		_attack()

func _physics_process(delta: float) -> void:
	attack_cooldown = maxf(0.0, attack_cooldown - delta)
	var input_dir := Input.get_vector("ui_left", "ui_right", "ui_up", "ui_down")
	if input_dir == Vector2.ZERO:
		input_dir = Vector2(
			float(Input.is_key_pressed(KEY_D)) - float(Input.is_key_pressed(KEY_A)),
			float(Input.is_key_pressed(KEY_S)) - float(Input.is_key_pressed(KEY_W))
		)
	var direction := (player.transform.basis * Vector3(input_dir.x, 0, input_dir.y)).normalized()
	if direction.length() > 0.1:
		player.velocity.x = direction.x * 6.5
		player.velocity.z = direction.z * 6.5
	else:
		player.velocity.x = move_toward(player.velocity.x, 0, 24 * delta)
		player.velocity.z = move_toward(player.velocity.z, 0, 24 * delta)
	if not player.is_on_floor():
		player.velocity.y -= 22.0 * delta
	elif Input.is_key_pressed(KEY_SPACE):
		_jump()
	player.move_and_slide()
	if touch_attack:
		_attack()
	if is_instance_valid(enemy):
		var to_player: Vector3 = player.global_position - enemy.global_position
		if to_player.length() > 2.0:
			enemy.position += to_player.normalized() * delta * 1.2
		status_label.text = "Враг: %d / 100 HP" % enemy_hp
	else:
		status_label.text = "Победа! Враг повержен."
	hp_label.text = "Здоровье: %d / 100" % player_hp

func _jump() -> void:
	if player.is_on_floor():
		player.velocity.y = 8.0

func _attack() -> void:
	if attack_cooldown > 0.0:
		return
	attack_cooldown = 0.55
	if is_instance_valid(enemy) and player.global_position.distance_to(enemy.global_position) < 3.2:
		enemy_hp = maxi(0, enemy_hp - 25)
		if enemy_hp == 0:
			enemy.queue_free()
