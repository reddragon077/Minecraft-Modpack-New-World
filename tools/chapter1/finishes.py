"""Build contract for the shared, headless ShipFinishes material generator."""
import struct

TERMINALS=("mining_terminal","navigation_terminal","structure_radar")
LIGHTS={"aqua","white","heat","violet","leaf","blue"}
INDUSTRIAL=LIGHTS | set(TERMINALS) | set("""
    alloy carbon seal porcelain latch titanium crimson upholstery bronze
    vent stripes keys head knuckle back optical ore pipe mask ceramic pot wheat1 wheat2 wheat3
    projection analysis sky pulse galley radar strata refit research_console archive_console service
""".split())
HULL=("ship_ceiling_panel","ship_floor_grate","ship_floor_panel","ship_hull_dark","ship_hull_light","ship_wall_panel")
GLAZING=("ship_window","fe_matrix_glass","warp_matrix_glass","engine_room_glass","ship_service_panel")
WALLS=("fe_matrix_wall","warp_matrix_wall","engine_room_wall")

def verify_png(jar,path,minimum):
    png=jar.read(path)
    assert png.startswith(b"\x89PNG\r\n\x1a\n"),path
    w,h=struct.unpack(">II",png[16:24])
    assert w==h and w>=minimum and w&(w-1)==0,(path,w,h)

def verify_surfaces(jar,materials):
    assert "net/newworld/player/ShipSurfaces.class" in jar.namelist()
    decor="assets/newworldcore/textures/block/decor/"
    matrix="assets/newworldmatrix/textures/block/"
    for name in materials:
        verify_png(jar,decor+name+".png",128)
    for room in ("fe_matrix","warp_matrix","engine_room"):
        for part in ("door","door_top","door_bottom","display"):
            verify_png(jar,f"{matrix}{room}_{part}.png",256)
    for name in (*HULL,*GLAZING,*WALLS,"ship_trim","ship_pillar","ship_warning_panel","ship_light_panel"):
        verify_png(jar,matrix+name+".png",128)
    for name in (*HULL,*GLAZING,*WALLS,"ayaz","koz","yorunge","glass"):
        size=128 if name in HULL+GLAZING+WALLS else 256
        frames=set()
        for m in range(17):
            if name in HULL and m<16:
                path=f"assets/newworldshipdecor/textures/block/{name}_normal_ctm_{m:02x}.png"
            elif name in GLAZING and m<16:
                path=matrix+f"{name}_ctm_{m:02x}.png"
            else:
                path=decor+f"skin_{name}_{m:02d}.png"
            verify_png(jar,path,size)
            frames.add(jar.read(path))
        assert len(frames)==17,name
    print("Verified 18 joined finishes, 306 distinct edge and corner sprites within their sets")
