import bpy, math
from mathutils import Vector
from pathlib import Path

# Arvendia infantry: procedural Blender asset, rigged and animated.
# Run: blender --background --python criar_soldado_arvendia.py
# Output: soldado_arvendia.glb beside this script.

bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
for datablocks in (bpy.data.meshes, bpy.data.curves, bpy.data.armatures, bpy.data.materials, bpy.data.actions):
    pass

def mat(name, color, metallic=0.0, roughness=0.45):
    m=bpy.data.materials.new(name); m.diffuse_color=(*color,1)
    m.use_nodes=True
    bs=m.node_tree.nodes.get('Principled BSDF')
    bs.inputs['Base Color'].default_value=(*color,1)
    bs.inputs['Metallic'].default_value=metallic
    bs.inputs['Roughness'].default_value=roughness
    return m

steel=mat('Aço prateado',(.48,.57,.62),.78,.27)
bright=mat('Aço polido',(.78,.83,.84),.82,.2)
dark=mat('Aço escurecido',(.12,.17,.2),.65,.34)
blue=mat('Azul heráldico',(.025,.095,.27),.25,.34)
blue2=mat('Azul capa',(.018,.055,.16),.12,.55)
gold=mat('Ouro envelhecido',(.72,.48,.13),.72,.26)
leather=mat('Couro',(.16,.075,.035),.05,.62)
skin=mat('Pele',(.48,.29,.19),0,.65)
black=mat('Fendas do elmo',(.012,.018,.022),.1,.4)

def uv(name, loc, scale, material, bone, seg=16, rings=10):
    bpy.ops.mesh.primitive_uv_sphere_add(segments=seg, ring_count=rings, location=loc)
    o=bpy.context.object; o.name=name; o.scale=scale; bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    o.data.materials.append(material); smooth(o); parent_bone(o,bone); return o

def cube(name, loc, scale, material, bone, bevel=.06):
    bpy.ops.mesh.primitive_cube_add(size=1, location=loc)
    o=bpy.context.object; o.name=name; o.dimensions=scale; bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    o.data.materials.append(material)
    if bevel:
        mod=o.modifiers.new('Bordas trabalhadas','BEVEL'); mod.width=bevel; mod.segments=2
        o.modifiers.new('Normais ponderadas','WEIGHTED_NORMAL')
    parent_bone(o,bone); return o

def cyl_between(name, a, b, radius, material, bone, vertices=12, r2=None):
    d=Vector(b)-Vector(a); mid=(Vector(a)+Vector(b))/2
    bpy.ops.mesh.primitive_cone_add(vertices=vertices, radius1=radius, radius2=radius if r2 is None else r2, depth=d.length, location=mid)
    o=bpy.context.object; o.name=name; o.rotation_mode='QUATERNION'; o.rotation_quaternion=d.to_track_quat('Z','Y')
    o.data.materials.append(material); bevel=o.modifiers.new('Arestas suaves','BEVEL'); bevel.width=.025; bevel.segments=2
    o.modifiers.new('Normais ponderadas','WEIGHTED_NORMAL'); parent_bone(o,bone); return o

def smooth(o):
    if o.type=='MESH':
        for p in o.data.polygons: p.use_smooth=True

# Skeleton first; local bone axes are chosen for easy posing.
arm_data=bpy.data.armatures.new('Esqueleto Arvendia')
arm=bpy.data.objects.new('Rig_Soldado_Arvendia',arm_data); bpy.context.collection.objects.link(arm)
bpy.context.view_layer.objects.active=arm; arm.select_set(True)
bpy.ops.object.mode_set(mode='EDIT')
bones={}
def bone(name, head, tail, parent=None, connected=False):
    b=arm_data.edit_bones.new(name); b.head=head; b.tail=tail
    if parent: b.parent=bones[parent]; b.use_connect=connected
    bones[name]=b
bone('root',(0,0,0),(0,0,.35))
bone('pelvis',(0,0,.9),(0,0,1.18),'root')
bone('spine',(0,0,1.18),(0,0,1.72),'pelvis')
bone('chest',(0,0,1.72),(0,0,2.05),'spine',True)
bone('neck',(0,0,2.05),(0,0,2.2),'chest',True)
bone('head',(0,0,2.2),(0,0,2.55),'neck',True)
for side, label in [(-1,'L'),(1,'R')]:
    bone('upper_arm.'+label,(side*.28,0,1.94),(side*.52,0,1.58),'chest')
    bone('forearm.'+label,(side*.52,0,1.58),(side*.58,0,1.28),'upper_arm.'+label,True)
    bone('hand.'+label,(side*.58,0,1.28),(side*.6,0,1.12),'forearm.'+label,True)
    bone('thigh.'+label,(side*.16,0,.98),(side*.19,0,.55),'pelvis')
    bone('shin.'+label,(side*.19,0,.55),(side*.19,0,.13),'thigh.'+label,True)
    bone('foot.'+label,(side*.19,0,.13),(side*.19,-.24,.08),'shin.'+label,True)
bone('sword',(0,0,0),(0,0,.3),'hand.R')
bone('shield',(0,0,0),(0,0,.3),'hand.L')
bpy.ops.object.mode_set(mode='OBJECT'); arm.show_in_front=True
arm_data.display_type='OCTAHEDRAL'

def parent_bone(obj, name):
    obj.parent=arm; obj.parent_type='BONE'; obj.parent_bone=name

# Body armor and underlayers
uv('Peitoral base',(0,0,1.78),(.34,.22,.42),dark,'chest')
uv('Peitoral aço',(0,-.035,1.81),(.32,.205,.39),steel,'chest')
uv('Placa central',(0,-.218,1.83),(.205,.035,.29),bright,'chest')
cube('Faixa central',(0,-.252,1.79),(.035,.018,.37),gold,'chest',.012)
uv('Gorget',(0,0,2.08),(.19,.18,.13),bright,'neck')
uv('Cinto',(0,0,1.31),(.32,.2,.09),leather,'pelvis')
cube('Fivela',(0,-.205,1.31),(.12,.035,.1),gold,'pelvis',.025)
for s,L in [(-1,'L'),(1,'R')]:
    # pauldrons, upper/lower arm plates, gauntlets
    uv('Ombreira.'+L,(s*.34,0,1.98),(.19,.22,.17),bright,'upper_arm.'+L)
    cyl_between('Braço superior.'+L,(s*.37,0,1.88),(s*.52,0,1.59),.105,steel,'upper_arm.'+L,10,.085)
    uv('Cotovelo.'+L,(s*.52,0,1.58),(.105,.11,.1),gold,'forearm.'+L)
    cyl_between('Braçadeira.'+L,(s*.52,0,1.55),(s*.58,0,1.29),.085,bright,'forearm.'+L,10,.07)
    uv('Manopla.'+L,(s*.59,-.005,1.23),(.105,.09,.12),steel,'hand.'+L)
    # articulated leg armor
    uv('Coxa.'+L,(s*.18,0,.77),(.145,.16,.27),dark,'thigh.'+L)
    uv('Joelheira.'+L,(s*.19,-.13,.55),(.115,.07,.12),bright,'shin.'+L)
    cyl_between('Greva.'+L,(s*.19,0,.52),(s*.19,0,.16),.105,steel,'shin.'+L,10,.075)
    uv('Bota.'+L,(s*.19,-.075,.105),(.13,.23,.09),leather,'foot.'+L)

# Helmet with visor, brow, cheek guards and crest
uv('Elmo',(0,0,2.31),(.235,.22,.27),bright,'head')
uv('Cúpula azul',(0,.015,2.48),(.18,.19,.12),steel,'head')
cube('Visor escuro',(0,-.205,2.32),(.31,.035,.075),black,'head',.025)
cube('Fenda do visor',(0,-.229,2.325),(.2,.012,.014),gold,'head',.004)
for s in [-1,1]:
    cube('Bochete.'+str(s),(s*.17,-.12,2.23),(.075,.12,.19),steel,'head',.025)
cyl_between('Crista do elmo',(0,0,2.53),(0,0,2.72),.025,gold,'head',8,.008)

# Royal blue cloth cape: segmented rigid cloth panels follow chest/spine.
cape=cube('Manto superior',(0,.19,1.87),(.52,.055,.42),blue2,'chest',.08)
cape.rotation_euler[0]=-.12
for i in range(3):
    panel=cube('Manto inferior '+str(i+1),(0,.22,1.48-i*.12),(.48-i*.025,.045,.16),blue2,'pelvis',.045)
# Gold shoulder trim and heraldic lion emblem on breast
for s in [-1,1]:
    uv('Broche capa '+str(s),(s*.25,-.11,2.04),(.045,.035,.045),gold,'chest')
# Shield attached to left hand: heraldic heater shield facing forward
shield=cube('Escudo de Arvendia',(-.67,-.12,1.45),(.38,.09,.5),blue,'shield',.07)
shield.rotation_euler[1]=-.08
cube('Borda escudo',(-.67,-.174,1.45),(.34,.025,.46),gold,'shield',.06)
# heraldic lion simplified as raised gold relief, not a flat image
uv('Centro brasão',(-.67,-.2,1.48),(.095,.025,.12),gold,'shield')
for z in [1.4,1.48,1.56]:
    cyl_between('Detalhe brasão',(-.67,-.22,z),(-.58,-.22,z+.04),.012,bright,'shield',6,.008)

# Sword in right hand, blade points upward when idle
cyl_between('Punho espada',(.60,-.03,1.13),(.60,-.03,1.37),.035,leather,'sword',8)
cyl_between('Guarda espada',(.48,-.03,1.37),(.72,-.03,1.37),.025,gold,'sword',8)
cyl_between('Lâmina espada',(.60,-.03,1.39),(.60,-.03,2.16),.045,bright,'sword',8,.006)

# Rigid geometry is parented to bones; animate bones, all pieces follow reliably.
def key_pose(action_name, frames):
    bpy.context.scene.frame_start=1; bpy.context.scene.frame_end=max(f for f,_ in frames)
    for bname, poses in frames:
        pb=arm.pose.bones[bname]; pb.rotation_mode='XYZ'
        for frame, rot in poses:
            pb.rotation_euler=rot; pb.keyframe_insert(data_path='rotation_euler',frame=frame,group=bname)
    act=arm.animation_data.action
    act.name=action_name
    for fc in act.fcurves:
        for kp in fc.keyframe_points: kp.interpolation='BEZIER'
    return act

# Create named actions one by one, then reset pose between clips.
arm.animation_data_create()
actions_to_export=[]
def new_action(name, end):
    bpy.context.scene.frame_set(1)
    for pb in arm.pose.bones: pb.rotation_euler=(0,0,0)
    bpy.ops.object.mode_set(mode='OBJECT')
    arm.animation_data.action=bpy.data.actions.new(name)
    actions_to_export.append(arm.animation_data.action)
    bpy.context.scene.frame_end=end

new_action('Idle',48)
for f,ang in [(1,0),(12,.025),(24,0),(36,-.025),(48,0)]:
    pb=arm.pose.bones['chest']; pb.rotation_euler[1]=ang; pb.keyframe_insert(data_path='rotation_euler',frame=f,group='chest')
    pb=arm.pose.bones['head']; pb.rotation_euler[1]=-ang*.5; pb.keyframe_insert(data_path='rotation_euler',frame=f,group='head')

new_action('Walk',24)
for f,phase in [(1,0),(7,1),(13,0),(19,-1),(25,0)]:
    for side,L in [(-1,'L'),(1,'R')]:
        a=phase*side*.48
        for bname,angle in [('thigh.'+L,a),('shin.'+L,max(0,-a)*.85),('upper_arm.'+L,-a*.55),('forearm.'+L,.08)]:
            pb=arm.pose.bones[bname]; pb.rotation_euler[1]=angle; pb.keyframe_insert(data_path='rotation_euler',frame=f,group=bname)
    pb=arm.pose.bones['spine']; pb.rotation_euler[1]=phase*.025; pb.keyframe_insert(data_path='rotation_euler',frame=f,group='spine')

new_action('Attack',20)
for f,armang,bodyang in [(1,0,0),(6,-1.05,-.12),(11,.85,.18),(16,.18,.04),(20,0,0)]:
    pb=arm.pose.bones['upper_arm.R']; pb.rotation_euler[1]=armang; pb.keyframe_insert(data_path='rotation_euler',frame=f,group='upper_arm.R')
    pb=arm.pose.bones['forearm.R']; pb.rotation_euler[1]=-.5*armang; pb.keyframe_insert(data_path='rotation_euler',frame=f,group='forearm.R')
    pb=arm.pose.bones['chest']; pb.rotation_euler[1]=bodyang; pb.keyframe_insert(data_path='rotation_euler',frame=f,group='chest')

# Preserve every clip as its own NLA strip for glTF export.\nfor action in actions_to_export:\n    track=arm.animation_data.nla_tracks.new()\n    track.name=action.name\n    track.strips.new(action.name, 1, action)\narm.animation_data.action=None\n\n# Return to idle and set useful export settings.\nbpy.context.scene.frame_set(1)
for obj in bpy.context.scene.objects:
    obj.select_set(False)
arm.select_set(True)
bpy.context.view_layer.objects.active=arm
bpy.ops.object.mode_set(mode='OBJECT')
bpy.context.scene.render.fps=24
bpy.context.scene.unit_settings.system='METRIC'
out=Path(__file__).resolve().parent/'soldado_arvendia.glb'
bpy.ops.export_scene.gltf(filepath=str(out),export_format='GLB',use_selection=False,export_animations=True,export_skins=True,export_apply=True,export_nla_strips=True)
print('Exportado:',out)
