"""Where the skills of each tree stand on the screen. Positions only: skills, costs, effects, ids and connections come from gen_trees.py.

Every tree is one root, four arms of six skills and four special perks that each join two arms. That makes a ring with spokes and four
loose ends, which can be bent into a picture. The skills screen fits the whole tree at its furthest zoom, so a low, wide shape shows bigger
icons. Keep 38 between skills and 22 between a line and a skill it does not belong to; gen_trees.py checks both.
"""
from itertools import combinations
from math import sin,cos,radians
def P(a,r): return (r*sin(radians(a)),-r*cos(radians(a)))   # clock angle, 0 is up
def mx(ps): return [(-x,y) for x,y in ps]
def my(ps): return [(x,-y) for x,y in ps]
# each: root, four arms of six in the order of the tree, the four specials (between arm 1 and 2, 2 and 3, 3 and 4, 4 and 1)
def swords():
    ur=[(d*.84,-d*.56) for d in (56,108,160,226,294,370)]; dr=[(d*.84,d*.58) for d in (54,106,166,214,262,314)]
    return (0,0),[ur,dr,mx(dr),mx(ur)],[(178,34),(0,146),(-178,34),(0,-80)]
def bow():
    up=[(-6,-48),(-24,-94),(-56,-136),(-98,-166),(-144,-186),(-196,-190)]
    r=[(44,0),(88,0),(132,0),(184,0),(236,0),(302,0)]; l=[(-46,0),(-92,0),(-138,0),(-186,0),(-234,0),(-290,0)]
    return (0,0),[up,r,my(up),l],[(62,-88),(62,88),(-98,68),(-98,-68)]
def gear():
    arms=[[P(a,44),P(a,86),P(a,130),P(a-17,182),P(a+9,192),P(a+31,164)] for a in (0,90,180,270)]
    return (0,0),arms,[P(a,118) for a in (45,135,225,315)]
def house():
    r=[(50,0),(100,0),(150,0),(208,-44),(146,-98),(82,-150)]
    up=[(0,-46),(0,-92),(0,-138),(0,-190),(0,-232),(56,-236)]
    d=[(0,42),(0,84),(0,126),(48,164),(100,176),(158,176)]
    return (0,0),[up,r,d,mx(r)],[(86,-72),(150,122),(-150,122),(-86,-72)]
def plant():
    up=[(0,-44),(0,-88),(0,-132),(0,-176),(0,-218),(0,-268)]
    r=[(44,0),(88,0),(134,0),(156,-54),(200,-84),(254,-66)]
    d=[(0,40),(0,80),(0,122),(-56,160),(0,166),(60,160)]
    return (0,0),[up,r,d,mx(r)],[(76,-104),(92,112),(-92,112),(-76,-104)]
def compass():
    ns=(42,82,124,166,208,256); ew=(46,90,136,186,238,298)
    a=[[P(t,d) for d in (ew if t%180 else ns)] for t in (0,90,180,270)]
    return (0,0),a,[P(t,84) for t in (45,135,225,315)]
def drop():
    up=[(0,-39),(0,-77),(0,-115),(0,-153),(0,-192),(0,-238)]
    r=[(44,12),(88,24),(134,36),(128,-26),(94,-90),(50,-158)]
    d=[(0,42),(0,86),(0,132),(0,176),(-48,192),(-102,186)]
    return (0,0),[up,r,d,mx(r)],[(56,-54),(92,104),(-92,104),(-56,-54)]
def eye():
    r=[(48,0),(96,0),(146,0),(262,0),(210,-54),(146,-102)]
    inv=lambda ps:[(-x,-y) for x,y in ps]
    up=[(0,-46),(0,-92),(0,-136),(-62,-138),(-126,-112),(-190,-68)]
    return (0,0),[up,r,inv(up),inv(r)],[P(a,122) for a in (45,135,225,315)]
SHAPES={"melee":swords,"ranged":bow,"engineer":gear,"builder":house,"farmer":plant,"explorer":compass,"blood":drop,"thaumaturgy":eye}

def place(tree,arms,specials):
    """{skill: (x, y)} centred on the screen; arms are the four arm names, specials the four perk skills, in the tree's order"""
    root,ps,sp=SHAPES[tree](); pos={"root":root}
    for a,p in zip(arms,ps): pos.update({f"{a}_{i}":q for i,q in enumerate(p)})
    pos.update(zip(specials,sp))
    mid=[(min(v)+max(v))/2 for v in zip(*pos.values())]
    return {k:(round(p[0]-mid[0]),round(p[1]-mid[1])) for k,p in pos.items()}
def faults(pos,links):
    """Skills too close together, lines that run through a skill, lines that cross"""
    def away(p,a,b):
        dx,dy=b[0]-a[0],b[1]-a[1]; t=max(0,min(1,((p[0]-a[0])*dx+(p[1]-a[1])*dy)/(dx*dx+dy*dy or 1))); return ((a[0]+t*dx-p[0])**2+(a[1]+t*dy-p[1])**2)**.5
    side=lambda p,q,r:(q[0]-p[0])*(r[1]-p[1])-(q[1]-p[1])*(r[0]-p[0])
    f=[f"{a} and {b} are too close" for a,b in combinations(pos,2) if max(abs(pos[a][0]-pos[b][0]),abs(pos[a][1]-pos[b][1]))<38]
    f+=[f"the line {a} to {b} runs through {q}" for a,b in links for q in pos if q not in (a,b) and away(pos[q],pos[a],pos[b])<22]
    for l,m in combinations(links,2):
        a,b,c,d=(pos[k] for k in l+m)
        if len({*l,*m})==4 and side(a,b,c)*side(a,b,d)<0 and side(c,d,a)*side(c,d,b)<0: f.append(f"{l} crosses {m}")
    return f
