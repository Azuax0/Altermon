"""Original Blender models. Run: blender --background --python tools/build_models.py"""
import bpy
import sys
import math
import json
from pathlib import Path
from mathutils import Vector

args = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else []
ROOT = Path(args[0]).resolve() if args else Path(__file__).resolve().parents[1]
for folder in ('art/blender', 'assets/models', 'art/previews'):
    (ROOT / folder).mkdir(parents=True, exist_ok=True)

def material(name, color):
    m = bpy.data.materials.new(name)
    m.diffuse_color = (*color, 1)
    m.use_nodes = True
    p = m.node_tree.nodes.get('Principled BSDF')
    p.inputs['Base Color'].default_value = (*color, 1)
    p.inputs['Roughness'].default_value = .72
    return m

M = {k: material(k, c) for k, c in {
    'coral': (.78,.18,.12), 'ember': (1,.42,.10), 'cream': (.94,.82,.59),
    'ivory': (1,.95,.78), 'clay': (.35,.075,.08), 'mint': (.34,.67,.48),
    'teal': (.055,.40,.38), 'leaf': (.12,.68,.52), 'root': (.30,.36,.22),
    'soil': (.16,.11,.095), 'ink': (.035,.045,.065), 'hair': (.15,.105,.19),
    'skin': (.76,.44,.29), 'gold': (.93,.59,.20), 'shine': (1,1,1)
}.items()}

def group(name, at=(0,0,0), parent=None):
    o = bpy.data.objects.new(name, None)
    bpy.context.collection.objects.link(o)
    o.parent, o.location, o.empty_display_size = parent, at, .08
    return o

def finish(o, name, color, parent, smooth=True):
    o.name, o.parent = name, parent
    o.data.materials.append(M[color])
    if hasattr(o.data, 'polygons'):
        for p in o.data.polygons:
            p.use_smooth = smooth
    return o

def ball(name, at, size, color, parent, smooth=True):
    bpy.ops.mesh.primitive_uv_sphere_add(segments=16, ring_count=10, location=at)
    o = bpy.context.object
    o.scale = size
    return finish(o,name,color,parent,smooth)

def box(name, at, size, color, parent, bevel=.035):
    bpy.ops.mesh.primitive_cube_add(size=1, location=at)
    o = bpy.context.object
    o.scale = size
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    mod = o.modifiers.new('Soft crafted edges','BEVEL')
    mod.width, mod.segments = bevel, 3
    o.modifiers.new('Weighted normals','WEIGHTED_NORMAL')
    return finish(o,name,color,parent,False)

def rod(name, a, b, radius, color, parent, tip=None):
    a,b = Vector(a),Vector(b)
    bpy.ops.mesh.primitive_cone_add(vertices=12,radius1=radius,
        radius2=radius if tip is None else tip,depth=(b-a).length,location=(a+b)/2)
    o = bpy.context.object
    o.rotation_euler = (b-a).to_track_quat('Z','Y').to_euler()
    mod = o.modifiers.new('Rounded ends','BEVEL')
    mod.width,mod.segments = min(radius*.22,.02),2
    return finish(o,name,color,parent)

def leaf(name,a,b,width,thickness,color,parent):
    a,b = Vector(a),Vector(b)
    d = (b-a).normalized()
    side = Vector((1,0,0))
    if abs(side.dot(d)) > .92:
        side = Vector((0,1,0))
    side = (side-d*side.dot(d)).normalized()
    normal = d.cross(side).normalized()
    mid = a.lerp(b,.49)
    verts = [a,b,mid-side*width,mid+side*width,mid+normal*thickness,mid-normal*thickness]
    faces = [(0,2,4),(0,4,3),(0,3,5),(0,5,2),(1,4,2),(1,3,4),(1,5,3),(1,2,5)]
    mesh = bpy.data.meshes.new(name)
    mesh.from_pydata(verts,[],faces)
    mesh.update()
    o = bpy.data.objects.new(name,mesh)
    bpy.context.collection.objects.link(o)
    mod = o.modifiers.new('Soft leaf edges','BEVEL')
    mod.width,mod.segments = min(width*.09,.014),2
    o.modifiers.new('Weighted normals','WEIGHTED_NORMAL')
    return finish(o,name,color,parent,False)

def ring(name,at,major,minor,color,parent,scale=(1,1,1)):
    bpy.ops.mesh.primitive_torus_add(major_segments=24,minor_segments=8,
        location=at,major_radius=major,minor_radius=minor)
    o = bpy.context.object
    o.scale = scale
    return finish(o,name,color,parent)

def line(name,points,radius,color,parent):
    curve = bpy.data.curves.new(name,'CURVE')
    curve.dimensions = '3D'
    curve.bevel_depth,curve.bevel_resolution = radius,2
    s = curve.splines.new('BEZIER')
    s.bezier_points.add(len(points)-1)
    for p,co in zip(s.bezier_points,points):
        p.co = co
        p.handle_left_type = p.handle_right_type = 'AUTO'
    o = bpy.data.objects.new(name,curve)
    bpy.context.collection.objects.link(o)
    return finish(o,name,color,parent)

def eyes(parent,x,y,z,size):
    for side in (-1,1):
        ball('Eye white',(side*x,y,z),(size,.046,size*1.16),'ivory',parent)
        ball('Pupil',(side*x,y-.038,z),(size*.52,.024,size*.77),'ink',parent)
        ball('Catchlight',(side*x-size*.19,y-.060,z+size*.34),(size*.19,.010,size*.21),'shine',parent)

def legs(parent,x,yf,yb,z,color):
    for name,px,py in [('LegFL',-x,yf),('LegFR',x,yf),('LegBL',-x,yb),('LegBR',x,yb)]:
        g = group(name,(px,py,z),parent)
        ball('Rounded haunch',(0,0,0),(.13,.14,.16),color,g)
        ball('Little foot',(0,-.025,-z+.105),(.135,.18,.105),color,g)
        for toe in (-.045,.045):
            ball('Toe',(toe,-.158,-z+.087),(.036,.038,.035),'cream',g)

def reactix(v):
    ball('Pottery body',(0,.04,.48),(.31,.40,.34),'coral',v)
    ball('Warm chest glaze',(0,-.283,.44),(.235,.115,.23),'cream',v)
    legs(v,.225,-.235,.275,.23,'coral')
    h = group('Head',(0,-.34,.91),v)
    ball('Sculpted head',(0,0,0),(.365,.31,.31),'coral',h)
    ball('Soft muzzle',(0,-.225,-.13),(.235,.15,.115),'cream',h)
    eyes(h,.163,-.275,.034,.105)
    ball('Nose',(0,-.365,-.10),(.058,.037,.036),'clay',h)
    line('Smile',[(-.075,-.358,-.163),(0,-.37,-.181),(.075,-.358,-.163)],.008,'clay',h)
    for s in (-1,1):
        leaf('Kiln ear',(s*.20,.015,.19),(s*.405,.005,.65),.16,.092,'coral',h)
        leaf('Ear glaze',(s*.222,-.068,.25),(s*.382,-.050,.572),.085,.023,'cream',h)
        leaf('Cheek fin',(s*.265,-.02,-.12),(s*.425,-.02,-.13),.073,.045,'ember',h)
        line('Brow',[(s*.092,-.275,.17),(s*.173,-.266,.185),(s*.242,-.246,.164)],.013,'clay',h)
    t = group('Tail',(0,.33,.44),v)
    rod('Tail stem',(0,0,0),(0,.23,.13),.085,'clay',t,.055)
    for x,y,z,w in [(-.24,.51,.51,.175),(0,.62,.69,.19),(.24,.50,.49,.175)]:
        leaf('Ember petal',(0,.17,.09),(x,y,z),w,.065,'coral',t)
        leaf('Glowing petal glaze',(x*.22,.28,.20),(x*.91,y*.96,z*.93),w*.46,.035,'ember',t)
    for x in (-.17,0,.17):
        ball('Glaze fleck',(x,-.35,.40),(.026,.019,.043),'gold',v)

def dockeroots(v):
    ball('Root body',(0,.025,.31),(.355,.40,.225),'mint',v)
    legs(v,.315,-.255,.29,.195,'root')
    ball('Planter shell',(0,.10,.52),(.45,.49,.25),'teal',v)
    for i in range(8):
        a = i*math.tau/8
        p = ball('Planter segment',(.335*math.cos(a),.10+.375*math.sin(a),.55),(.165,.17,.215),'cream' if i%2 else 'mint',v)
        p.rotation_euler.z = a
    ring('Planter rim',(0,.10,.705),.365,.057,'cream',v,(1,1.12,.8))
    ball('Garden soil',(0,.10,.713),(.35,.39,.055),'soil',v)
    for i in range(7):
        a = i*math.tau/7
        start = (.10*math.cos(a),.10+.10*math.sin(a),.73)
        end = (.35*math.cos(a),.10+.34*math.sin(a),.99+(i%3)*.06)
        rod('Plant stalk',start,end,.022,'mint',v)
        leaf('Garden leaf',start,end,.14,.036,'leaf' if i%2 else 'teal',v)
        line('Leaf vein',[start,Vector(start).lerp(Vector(end),.55),end],.009,'mint',v)
    h = group('Head',(0,-.44,.405),v)
    ball('Gentle face',(0,0,0),(.285,.26,.245),'mint',h)
    ball('Snout',(0,-.213,-.065),(.222,.108,.10),'cream',h)
    eyes(h,.142,-.218,.065,.083)
    line('Smile',[(-.09,-.302,-.075),(0,-.323,-.10),(.09,-.302,-.075)],.007,'root',h)
    for s in (-1,1):
        ball('Nostril',(s*.055,-.315,-.029),(.015,.009,.012),'root',h)
    t = group('Tail',(0,.49,.29),v)
    leaf('Root tail',(0,0,0),(0,.24,.045),.085,.060,'root',t)

def explorer(v):
    rod('Flared field coat',(0,0,.72),(0,0,1.26),.285,'cream',v,.215)
    box('Coral tunic',(0,-.205,.97),(.17,.055,.43),'coral',v,.018)
    ring('Coat hem',(0,0,.735),.257,.023,'gold',v,(1,1,.8))
    for s,name in [(-1,'LegFL'),(1,'LegFR')]:
        g = group(name,(s*.145,.015,.77),v)
        rod('Trouser',(0,0,-.04),(0,0,-.58),.092,'teal',g,.068)
        ball('Walking boot',(0,-.06,-.665),(.113,.183,.105),'hair',g)
        box('Boot sole',(0,-.06,-.73),(.225,.32,.045),'coral',g,.014)
        arm = group('ArmL' if s<0 else 'ArmR',(s*.23,0,1.205),v)
        rod('Coat sleeve',(0,0,0),(s*.092,-.03,-.30),.11,'cream',arm,.077)
        ring('Cuff',(s*.092,-.03,-.29),.077,.016,'coral',arm)
        ball('Mitten',(s*.095,-.035,-.385),(.080,.075,.10),'skin',arm)
        leaf('Collar',(s*.035,-.17,1.28),(s*.14,-.224,1.10),.053,.018,'ivory',v)
        rod('Backpack strap',(s*.16,-.17,1.22),(s*.19,-.18,.91),.025,'teal',v)
    group('LegBL',parent=v)
    group('LegBR',parent=v)
    box('Explorer backpack',(0,.255,1.025),(.40,.245,.44),'teal',v,.085)
    box('Backpack pocket',(0,.40,.98),(.27,.09,.20),'mint',v,.035)
    box('Pocket clasp',(0,.453,1.0),(.052,.026,.056),'gold',v,.01)
    h = group('Head',(0,-.005,1.49),v)
    ball('Face',(0,0,0),(.20,.175,.226),'skin',h)
    for s in (-1,1):
        ball('Ear',(s*.195,0,-.012),(.042,.05,.065),'skin',h)
    eyes(h,.073,-.163,.017,.043)
    ball('Nose',(0,-.181,-.038),(.029,.039,.033),'skin',h)
    line('Smile',[(-.042,-.17,-.088),(0,-.181,-.10),(.042,-.17,-.088)],.005,'clay',h)
    ball('Hair volume',(0,.025,.135),(.219,.186,.144),'hair',h,False)
    for x,z,r in [(-.135,.095,.092),(-.065,.148,.105),(.035,.17,.10),(.13,.14,.075)]:
        ball('Swept fringe',(x,-.119,z),(r,.071,r*.84),'hair',h,False)
    ring('Coral scarf',(0,0,1.302),.147,.047,'coral',v,(1,.9,1))
    leaf('Scarf front',(-.105,-.145,1.30),(-.075,-.24,1.04),.061,.022,'coral',v)
    t = group('Tail',(0,.11,1.31),v)
    leaf('Scarf flying end',(0,0,0),(.20,.36,-.15),.08,.024,'coral',t)

report = []
def build(slug,height,maker):
    bpy.ops.object.select_all(action='SELECT')
    bpy.ops.object.delete(use_global=False)
    root = group(slug)
    visual = group('Visuals',parent=root)
    maker(visual)
    # glTF is triangles: explicitly convert curved accents before exporting.
    bpy.ops.object.select_all(action='DESELECT')
    curves = [o for o in root.children_recursive if o.type == 'CURVE']
    if curves:
        for o in curves:
            o.select_set(True)
        bpy.context.view_layer.objects.active = curves[0]
        bpy.ops.object.convert(target='MESH')
    bpy.context.view_layer.update()
    meshes = [o for o in root.children_recursive if o.type == 'MESH']
    zs = [(o.matrix_world @ Vector(c)).z for o in meshes for c in o.bound_box]
    scale = height/(max(zs)-min(zs))
    visual.scale = (scale,)*3
    visual.location.z = -min(zs)*scale
    root['asset_origin'] = 'Original procedural model; Blender Z up, facing -Y'
    root['height_m'] = height
    bpy.context.view_layer.update()
    bpy.ops.object.select_all(action='DESELECT')
    for o in [root] + list(root.children_recursive):
        o.select_set(True)
    bpy.context.view_layer.objects.active = root
    bpy.ops.export_scene.gltf(filepath=str(ROOT/'assets/models'/f'{slug}.glb'),
        export_format='GLB',use_selection=True,export_apply=True,
        export_animations=False,export_yup=True,export_cameras=False,export_lights=False)
    scene = bpy.context.scene
    scene.render.engine = 'BLENDER_EEVEE_NEXT'
    scene.world.color = (.18,.18,.18)
    bpy.ops.object.camera_add(location=(height*1.9,-height*2.8,height*1.65))
    cam = bpy.context.object
    cam.rotation_euler = (Vector((0,0,height*.49))-cam.location).to_track_quat('-Z','Y').to_euler()
    cam.data.type,cam.data.ortho_scale = 'ORTHO',height*1.65
    scene.camera = cam
    for at,power,size in [((3,-4,5),700,5),((-3,-1,3),450,4),((1,3,4),850,3)]:
        bpy.ops.object.light_add(type='AREA',location=at)
        lamp = bpy.context.object
        lamp.data.energy,lamp.data.shape,lamp.data.size = power,'DISK',size
        lamp.rotation_euler = (Vector((0,0,height*.5))-lamp.location).to_track_quat('-Z','Y').to_euler()
    scene.render.resolution_x = scene.render.resolution_y = 600
    scene.render.resolution_percentage = 100
    scene.render.film_transparent = True
    scene.render.image_settings.file_format = 'PNG'
    scene.render.filepath = str(ROOT/'art/previews'/f'{slug}.png')
    bpy.ops.wm.save_as_mainfile(filepath=str(ROOT/'art/blender'/f'{slug}.blend'))
    bpy.ops.render.render(write_still=True)
    report.append(dict(model=slug,height_m=height,mesh_count=len(meshes),pivot='ground',front='Blender -Y, glTF +Z'))
    print(f'BUILT {slug}: {height:.2f}m; {len(meshes)} meshes')

build('reactix',1.5,reactix)
build('dockeroots',1.1,dockeroots)
build('explorer',1.8,explorer)
(ROOT/'art'/'model_report.json').write_text(json.dumps(report,indent=2),encoding='utf-8')
