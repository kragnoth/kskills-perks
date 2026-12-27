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
    ur=[(d*.8,-d*.6) for d in (54,107,160,216,272,340)]; dr=[(d*.8,d*.6) for d in (49,98,147,196,245,300)]
    return (0,0),[ur,dr,mx(dr),mx(ur)],[(142,-6),(0,160),(-142,-6),(0,-84)]
def bow():
    up=[(-6,-48),(-24,-94),(-56,-136),(-98,-166),(-144,-186),(-196,-190)]
    r=[(44,0),(88,0),(132,0),(184,0),(236,0),(302,0)]; l=[(-46,0),(-92,0),(-138,0),(-186,0),(-234,0),(-290,0)]
    return (0,0),[up,r,my(up),l],[(62,-88),(62,88),(-98,68),(-98,-68)]
def gear():
    arms=[[P(a-15,43),P(a-15,85),P(a-15,128),P(a-13,186),P(a+11,186),P(a+11,148)] for a in (0,90,180,270)]
    return (0,0),arms,[P(a+33,128) for a in (0,90,180,270)]
def house():
    r=[(46,0),(92,0),(140,0),(196,30),(244,62),(244,124)]
    up=[(0,-42),(0,-84),(0,-126),(0,-170),(38,-204),(92,-216)]
    d=[(0,40),(0,80),(0,124),(36,164),(84,184),(140,188)]
    return (0,0),[up,r,d,mx(r)],[(70,-63),(140,124),(-140,124),(-70,-63)]
def carrot():
    crown=[(44,0),(88,0),(132,0),(180,0),(228,0),(284,0)]
    low=[(14,40),(54,58),(98,86),(138,112),(182,132),(238,146)]
    tip=[(-50,0),(-100,0),(-152,0),(-198,0),(-242,0),(-292,0)]
    up=[(x,-y) for x,y in low]
    return (0,0),[up,crown,low,tip],[(140,-44),(140,44),(-40,84),(-40,-84)]
def ship():
    up=[(0,-46),(0,-94),(0,-144),(0,-194),(48,-184),(104,-198)]
    r=[(48,-2),(97,-6),(148,-14),(196,-36),(242,-58),(294,-82)]
    l=[(-48,-2),(-97,-4),(-148,-8),(-198,-20),(-206,-66),(-254,-80)]
    d=[(0,40),(0,78),(0,116),(-52,146),(-104,130),(-160,148)]
    return (0,0),[up,r,d,l],[(122,-86),(108,84),(-108,84),(-62,-58)]
def drop():
    up=[(0,-39),(0,-77),(0,-115),(0,-153),(0,-191),(0,-244)]
    r=[(43,8),(87,18),(132,30),(118,-42),(86,-110),(46,-172)]
    d=[(0,42),(0,86),(0,132),(-60,166),(0,176),(60,166)]
    return (0,0),[up,r,d,mx(r)],[(54,-46),(94,98),(-94,98),(-54,-46)]
def eye():
    r=[(42,0),(82,0),(124,0),(236,0),(188,-54),(128,-98)]
    inv=lambda ps:[(-x,-y) for x,y in ps]
    up=[(0,-42),(0,-84),(0,-128),(-62,-124),(-128,-98),(-188,-54)]
    return (0,0),[up,r,inv(up),inv(r)],[P(a,122) for a in (45,135,225,315)]
SHAPES={"melee":swords,"ranged":bow,"engineer":gear,"builder":house,"farmer":carrot,"explorer":ship,"blood":drop,"thaumaturgy":eye}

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
