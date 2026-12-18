package com.example.model

enum class GameMode {
    MAZE,
    WARGAMES,
    ARCHIVE
}

data class MazeLevel(
    val name: String,
    val map: List<String>,
    val isSecret: Boolean = false
)

data class MazeState(
    val levelIndex: Int = 0,
    val grid: List<List<Char>> = emptyList(),
    val playerX: Int = 1,
    val playerY: Int = 1,
    val chipsTotal: Int = 0,
    val chipsGot: Int = 0,
    val discoveredNesteggTiles: Set<Pair<Int, Int>> = emptySet(),
    val message: String = "",
    val levelCompleted: Boolean = false
)

data class WarFlash(
    val x: Float,
    val y: Float,
    val timestampMs: Long,
    val isGold: Boolean = false
)

data class WarState(
    val turn: Int = 1,
    val maxTurns: Int = 24,
    val defcon: Int = 3,
    val pop: Float = 100f,
    val shield: Int = 0,
    val diplo: Int = 0,
    val aiStr: Float = 60f,
    val over: Boolean = false,
    val result: String = "",
    val scans: List<Int> = List(24) { 0 },
    val drops: Set<Int> = emptySet(),
    val hinted: Set<Int> = emptySet(),
    val collectedSectors: Set<Int> = emptySet(),
    val flashes: List<WarFlash> = emptyList(),
    val intel: Int = 0,
    val selectedSector: Int = 1,
    val logs: List<String> = emptyList(),
    val message: String = ""
)

enum class SchematicId {
    DYSON_SPHERE,
    METATRON_HYPERCUBE,
    BLACK_HOLE_MAPPING,
    GENESIS_TERRAFORMING,
    AI_PLATFORM
}

data class SchematicCache(
    val id: SchematicId,
    val title: String,
    val filename: String,
    val description: String,
    val requires: Int,
    val cacheSource: String,
    val htmlContent: String
)

object GameContent {
    val MAZE_LEVELS = listOf(
        MazeLevel(
            name = "Level 1 — First Steps",
            map = listOf(
                "####################",
                "#P....o......#.....#",
                "#.###.#####..#.###.#",
                "#...#.....#..#...#.#",
                "###.#####.#.###.#..#",
                "#...#...#.#...#.#.##",
                "#.###.#.#.###.#.#..#",
                "#.....#.#...#.#.##.#",
                "#.#####.###.#.#..#.#",
                "#.#...#...#.#.##.#.#",
                "#.#.#.###.#.#....#.#",
                "#.#.#...#.#.######.#",
                "#.#.###.#.#......#*#",
                "#.#...#.#.######.#.#",
                "#.###.#.#......#.#.#",
                "#...#.#.######.#.#.#",
                "###.#.#......#.#.#.#",
                "#o..#..######.#...##",
                "#....#........#.E..#",
                "####################"
            )
        ),
        MazeLevel(
            name = "Level 2 — False Walls",
            map = listOf(
                "####################",
                "#P..#......o....#..#",
                "##..#.######.#..#..#",
                "#...#.#....#.##.#.##",
                "#.###.#.##.#....#.#",
                "#...#.#.#..####.#.##",
                "###.#.#.##....#.#.##",
                "#o..#.#..######.#.##",
                "#.##..#........#..##",
                "#..#####.######.##.#",
                "##.#...#.#....#..#.#",
                "#..#.o.#.#.##.#.##.#",
                "#.##.###.#..#.#...##",
                "#....#...#.##.###.*#",
                "#.##.#.###....#.#..#",
                "#.#..#...#.##.#.#.##",
                "#.#.####.#...#.#..##",
                "#.#......#.###.##.##",
                "#..######.#....#.E.#",
                "####################"
            )
        ),
        MazeLevel(
            name = "Level 3 — The Vault",
            map = listOf(
                "####################",
                "#P.o...#.....#....o#",
                "#.##.#..#.##.#.##.##",
                "#....#.##...#.#..#.#",
                "##.#.#..###.#.#.##.#",
                "#..#.#.#...#.#.#..##",
                "#.##.#.#.#.#.#.#.###",
                "#....#.#.#...#.#..##",
                "#.######.#####.##.##",
                "#......#.....#....##",
                "#.####.#####.#.##.##",
                "#.#..#.....#.#.#..##",
                "#.#.######.#.#.##.##",
                "#.#......#.#.#...*##",
                "#.######.#.#.#####.#",
                "#o.....#.#.#.....#.#",
                "#####.#.#.#.#####..#",
                "#.....#.#.#.....##.#",
                "#.#####.#.#####.#E.#",
                "####################"
            )
        ),
        MazeLevel(
            name = "Level 4 — ★ SECRET ARCHIVE ★",
            map = listOf(
                "####################",
                "#..................#",
                "#.P......##......E.#",
                "#........##........#",
                "#..................#",
                "#....##########....#",
                "#....#........#....#",
                "#....#........#....#",
                "#....#........#....#",
                "#....##########....#",
                "#..................#",
                "#..................#",
                "#..................#",
                "#..................#",
                "#..................#",
                "#..................#",
                "#..................#",
                "#..................#",
                "#..................#",
                "####################"
            ),
            isSecret = true
        )
    )

    val LEVEL_CACHE_NAMES = mapOf(
        0 to "Dyson Sphere cache",
        1 to "Metatron Hypercube + Black-Hole caches",
        2 to "Genesis + AI Platform caches"
    )

    const val WAR_COLS = 6
    const val WAR_ROWS = 4
    const val WAR_MAX_TURNS = 24

    val WAR_SECTORS: List<String> get() = WorldGeoData.SECTOR_NAMES

    val WAR_LAND: List<List<Pair<Float, Float>>> by lazy {
        WorldGeoData.COASTLINES.map { poly ->
            poly.map { (lat, lon) ->
                WorldGeoData.lonToNormX(lon) to WorldGeoData.latToNormY(lat)
            }
        }
    }

    val WAR_PLAYER_CITIES: List<Pair<Float, Float>> by lazy {
        WorldGeoData.REAL_CITIES
            .filter { it.faction == CityFaction.ALLIED }
            .map { it.normX to it.normY }
    }

    val WAR_AI_CITIES: List<Pair<Float, Float>> by lazy {
        WorldGeoData.REAL_CITIES
            .filter { it.faction == CityFaction.ADVERSARY }
            .map { it.normX to it.normY }
    }

    fun sectorCode(index: Int): String {
        val col = ('A'.code + (index % WAR_COLS)).toChar()
        val row = 1 + (index / WAR_COLS)
        return "$col$row"
    }

    fun sectorName(index: Int): String = WAR_SECTORS.getOrElse(index) { "SECTOR $index" }

    val SCHEMATIC_CACHES = listOf(
        SchematicCache(
            id = SchematicId.DYSON_SPHERE,
            title = "Cache 1 — Dyson Sphere Project",
            filename = "dyson-sphere.html",
            description = "Swarm architecture, power calculator + orbit visual.",
            requires = 1,
            cacheSource = "Level 1 nestegg",
            htmlContent = """<!doctype html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>Dyson Sphere Project</title><style>body{font-family:system-ui,sans-serif;padding:16px;max-width:780px;margin:0 auto;background:#05080f;color:#dcecff}h2{color:gold}label{display:block;margin:8px 0 2px}input[type=range]{width:100%}#out{background:#0b1626;border:1px solid #335;border-radius:8px;padding:10px;white-space:pre-wrap}canvas{width:100%;border:1px solid #335;border-radius:8px;background:#02040a}.warn{color:#ffb3b3}</style></head><body><h2>Dyson Sphere Project — swarm concept</h2><p>Concept study: a modular collector <b>swarm</b> (not a solid shell) that shares starlight duty across millions of steerable stations. Tune the swarm, watch coverage and power update. This is a planning toy, not a build manual.</p><label>Star luminosity: <span id='lumV'>1.0</span> × Sun</label><input id='lum' type='range' min='0.2' max='5' step='0.1' value='1'><label>Swarm radius: <span id='radV'>1.0</span> AU</label><input id='rad' type='range' min='0.3' max='3' step='0.1' value='1'><label>Collectors: <span id='nV'>2000</span></label><input id='n' type='range' min='100' max='20000' step='100' value='2000'><label>Area per collector: <span id='aV'>50</span> km²</label><input id='area' type='range' min='1' max='500' step='1' value='50'><label>Conversion efficiency: <span id='eV'>25</span>%</label><input id='eff' type='range' min='5' max='60' step='1' value='25'><p id='out'></p><canvas id='cv' width='640' height='320'></canvas><p class='warn'>Safety note: large-scale energies demand autonomous collision-avoidance, end-of-life deorbit, and no-go keep-out zones — steering comes first.</p><script>var lum=document.getElementById('lum'),rad=document.getElementById('rad'),n=document.getElementById('n'),area=document.getElementById('area'),eff=document.getElementById('eff'),out=document.getElementById('out');function fmt(x){if(x>=1e24)return (x/1e24).toFixed(2)+' YW';if(x>=1e21)return (x/1e21).toFixed(2)+' ZW';if(x>=1e18)return (x/1e18).toFixed(2)+' EW';if(x>=1e15)return (x/1e15).toFixed(2)+' PW';return x.toExponential(2)+' W';}function upd(){var L=parseFloat(lum.value),R=parseFloat(rad.value),N=parseInt(n.value,10),A=parseFloat(area.value),e=parseFloat(eff.value)/100;document.getElementById('lumV').textContent=L.toFixed(1);document.getElementById('radV').textContent=R.toFixed(1);document.getElementById('nV').textContent=N;document.getElementById('aV').textContent=A;document.getElementById('eV').textContent=Math.round(e*100);var sphere=4*Math.PI*Math.pow(R*1.496e11,2);var coll=N*A*1e6;var cov=Math.min(1,coll/sphere);var raw=L*3.828e26*cov;var use=raw*e;out.textContent='Coverage: '+(cov*100).toFixed(4)+'% of sky\nIntercepted: '+fmt(raw)+'\nUsable (after efficiency): '+fmt(use)+'\n≈ '+Math.round(use/1.5e13)+'× present human civilization energy use';}lum.oninput=upd;rad.oninput=upd;n.oninput=upd;area.oninput=upd;eff.oninput=upd;upd();var cv=document.getElementById('cv'),cx=cv.getContext('2d'),t=0;function draw(){t+=0.01;cx.fillStyle='#02040a';cx.fillRect(0,0,cv.width,cv.height);var sx=cv.width/2,sy=cv.height/2;var g=cx.createRadialGradient(sx,sy,2,sx,sy,40);g.addColorStop(0,'#fff7cc');g.addColorStop(0.4,'gold');g.addColorStop(1,'rgba(255,180,0,0)');cx.fillStyle=g;cx.beginPath();cx.arc(sx,sy,40,0,7);cx.fill();var N=parseInt(n.value,10);var show=Math.min(600,N);for(var i=0;i<show;i++){var ring=60+((i*37)%120);var sp=0.2+((i*13)%10)/40;var a=t*sp+i*2.399;var x=sx+Math.cos(a)*ring*1.4,y=sy+Math.sin(a)*ring*0.55;cx.fillStyle='rgba(140,220,255,0.85)';cx.fillRect(x,y,2,2);}requestAnimationFrame(draw);}draw();</script></body></html>"""
        ),
        SchematicCache(
            id = SchematicId.METATRON_HYPERCUBE,
            title = "Cache 2 — Metatron Hypercube + Eden Protocol",
            filename = "metatron-hypercube.html",
            description = "13-sphere lattice visual + Eden rule toggles + language demo.",
            requires = 2,
            cacheSource = "Level 2 nestegg (part A)",
            htmlContent = """<!doctype html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>Metatron Hypercube + Eden Protocol</title><style>body{font-family:system-ui,sans-serif;padding:16px;max-width:780px;margin:0 auto;background:#0a0714;color:#e8ddff}h2{color:#c9a7ff}svg{width:100%;max-width:420px;display:block;margin:8px auto;background:#060310;border:1px solid #554;border-radius:8px}.row{display:flex;gap:8px;flex-wrap:wrap;margin:8px 0}button{cursor:pointer;background:#241b3d;color:#fff;border:1px solid #776;padding:6px 10px;border-radius:6px}button.on{background:#3d6b35;border-color:#7f7}#log{background:#05030c;border:1px solid #554;border-radius:8px;padding:10px;white-space:pre-wrap;min-height:90px}textarea{width:100%;height:90px;font-family:monospace}.pill{display:inline-block;padding:2px 8px;border-radius:20px;font-size:12px;border:1px solid #777;margin-right:6px}</style></head><body><h2>Metatron Hypercube Program + Eden Protocol</h2><p>Concept: a 13-node lattice (Metatron's cube) used as an <b>addressing + permission map</b> for programs. Every routine must pass the four Eden gates before it can actuate.</p><svg viewBox='0 0 200 200' id='cube'><g id='edges' stroke='#6f5bd8' stroke-width='0.7' opacity='0.8'></g><g id='nodes'></g></svg><div class='row'><button id='g0'>Containment</button><button id='g1'>Consent</button><button id='g2'>Reversibility</button><button id='g3'>Audit</button></div><div><span class='pill' id='st'>EDEN: checking…</span><span style='font-size:13px'>all four gates must be ON to actuate</span></div><h3>Metatron language demo</h3><div class='row'><button data-p='hello'>load HELLO</button><button data-p='seal'>load SEAL</button><button data-p='grow'>load GROW (risky)</button><button id='run'>▶ run</button></div><textarea id='src'></textarea><div id='log'></div><script>var R=62,pts=[[100,100]];for(var i=0;i<6;i++){var a=Math.PI/3*i-Math.PI/6;pts.push([100+R*Math.cos(a),100+R*Math.sin(a)]);}for(var j=0;j<6;j++){var b=Math.PI/3*j;pts.push([100+(R/1.75)*Math.cos(b),100+(R/1.75)*Math.sin(b)]);}var e=document.getElementById('edges'),ns=document.getElementById('nodes'),s='';for(var m=0;m<pts.length;m++){for(var k=m+1;k<pts.length;k++){s+='<line x1='+pts[m][0]+' y1='+pts[m][1]+' x2='+pts[k][0]+' y2='+pts[k][1]+' />';}}e.innerHTML=s;var h='';for(var q=0;q<pts.length;q++){h+='<circle cx='+pts[q][0]+' cy='+pts[q][1]+' r='+(q===0?7:5.5)+' fill='+(q===0?'gold':'#241b3d')+' stroke=#c9a7ff stroke-width=1.2 />';}ns.innerHTML=h;var gates=[true,true,true,true];function paint(){for(var i=0;i<4;i++){document.getElementById('g'+i).className=gates[i]?'on':'';}var ok=gates[0]&&gates[1]&&gates[2]&&gates[3];document.getElementById('st').textContent=ok?'EDEN: OPEN — actuation allowed':'EDEN: SEALED — actuation blocked';e.setAttribute('opacity',ok?'1':'0.25');}for(var z=0;z<4;z++){(function(i){document.getElementById('g'+i).onclick=function(){gates[i]=!gates[i];paint();};})(z);}paint();var P={hello:'emit greet "hello, garden"\naudit trace\nseal output',seal:'sense soil-moisture\nseal plan within containment\nrequest consent\naudit trace\nactuate drip-valve 200ms',grow:'sense all\nactuate geo-engineering NOW\nskip consent'};var btns=document.querySelectorAll('[data-p]');for(var b=0;b<btns.length;b++){btns[b].onclick=function(){document.getElementById('src').value=P[this.getAttribute('data-p')];};}document.getElementById('src').value=P.seal;document.getElementById('run').onclick=function(){var src=document.getElementById('src').value.toLowerCase(),log=document.getElementById('log'),ok=gates[0]&&gates[1]&&gates[2]&&gates[3];var out='> parsing metatron source…\n';var bad=[];if(src.indexOf('skip consent')>=0||src.indexOf('now')>=0&&src.indexOf('request consent')<0)bad.push('consent gate: actuation without consent');if(src.indexOf('actuate')>=0&&src.indexOf('seal')<0&&src.indexOf('containment')<0)bad.push('containment gate: unsealed actuation');if(src.indexOf('audit')<0)bad.push('audit gate: no trace emitted');if(!ok)bad.push('eden gates: panel currently sealed');if(bad.length){out+='EDEN BLOCKED:\n - '+bad.join('\n - ')+'\nNothing actuated. Fix source + open gates.';}else{out+='EDEN OPEN: trace sealed, consent recorded.\nSimulated actuation complete (no real hardware touched).';}log.textContent=out;};</script></body></html>"""
        ),
        SchematicCache(
            id = SchematicId.BLACK_HOLE_MAPPING,
            title = "Cache 3 — Black Hole + Wormhole Mapping",
            filename = "blackhole-wormhole.html",
            description = "Shadow + disk visual, throat-stability toy, survey grid.",
            requires = 2,
            cacheSource = "Level 2 nestegg (part B)",
            htmlContent = """<!doctype html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>Black Hole + Wormhole Mapping</title><style>body{font-family:system-ui,sans-serif;padding:16px;max-width:800px;margin:0 auto;background:#000;color:#cfe6ff}h2{color:#8fd0ff}input{width:100%}canvas{width:100%;border:1px solid #2a4a66;border-radius:8px;background:#010204}#out{background:#06121f;border:1px solid #2a4a66;border-radius:8px;padding:10px;white-space:pre-wrap}table{border-collapse:collapse;width:100%;font-size:13px}td,th{border:1px solid #2a4a66;padding:4px 6px}</style></head><body><h2>Black Hole Project — wormhole-area mapping concept</h2><p>Survey concept: stand-off drones map lensing + timing delays to triangulate the throat region.</p><label>Mass: <span id='mV'>10</span> × Sun</label><input id='mass' type='range' min='1' max='100' step='1' value='10'><label>Spin a*: <span id='sV'>0.70</span></label><input id='spin' type='range' min='0' max='0.998' step='0.01' value='0.7'><label>Exotic throat support: <span id='eV'>40</span>%</label><input id='exo' type='range' min='0' max='100' step='1' value='40'><p id='out'></p><canvas id='cv' width='640' height='340'></canvas><h3>Notional survey grid (stand-off, no crossing)</h3><table><tr><th>Waypoint</th><th>Range (Rs)</th><th>Task</th><th>Abort if</th></tr><tr><td>K1 far field</td><td>500</td><td>clock sync, lensing baseline</td><td>clock drift &gt; 1ms</td></tr><tr><td>K2 mid field</td><td>50</td><td>disk spectra, timing</td><td>flux spike ×10</td></tr><tr><td>K3 near field</td><td>10</td><td>photon-ring astrometry</td><td>any autonomous fault</td></tr><tr><td>K4 throat watch</td><td>3 (remote only)</td><td>delay mapping, no probe committed</td><td>always remote</td></tr></table><script>var mass=document.getElementById('mass'),spin=document.getElementById('spin'),exo=document.getElementById('exo'),out=document.getElementById('out');function upd(){var M=parseFloat(mass.value),a=parseFloat(spin.value),E=parseFloat(exo.value);document.getElementById('mV').textContent=M;document.getElementById('sV').textContent=a.toFixed(2);document.getElementById('eV').textContent=E;var Rs=2.95*M;var stab=Math.max(0,Math.min(100,E-(1-a)*40));out.textContent='Schwarzschild radius Rs ≈ '+Rs.toFixed(1)+' km\nPhoton sphere ≈ '+(1.5*Rs).toFixed(1)+' km | shadow ≈ '+(5.2*Rs).toFixed(1)+' km diameter-equivalent\nThroat stability toy-model: '+stab.toFixed(0)+'%';}mass.oninput=upd;spin.oninput=upd;exo.oninput=upd;upd();var cv=document.getElementById('cv'),cx=cv.getContext('2d');function draw(){cx.fillStyle='#010204';cx.fillRect(0,0,cv.width,cv.height);var x0=cv.width*0.32,y0=cv.height*0.55;var M=parseFloat(mass.value),a=parseFloat(spin.value);var sh=26+M*0.35;cx.save();cx.translate(x0,y0);cx.rotate(-0.35);for(var i=0;i<3;i++){cx.strokeStyle=i===1?'rgba(255,170,60,0.9)':'rgba(255,120,40,0.35)';cx.lineWidth=i===1?7:12;cx.beginPath();cx.ellipse(0,0,sh*1.7+i*10,sh*0.5+i*4,0,0,7);cx.stroke();}cx.restore();cx.fillStyle='#000';cx.beginPath();cx.arc(x0,y0,sh*(1-0.15*a),0,7);cx.fill();cx.strokeStyle='rgba(140,200,255,0.8)';cx.lineWidth=1.5;cx.beginPath();cx.arc(x0,y0,sh*(1-0.15*a),0,7);cx.stroke();requestAnimationFrame(draw);}draw();</script></body></html>"""
        ),
        SchematicCache(
            id = SchematicId.GENESIS_TERRAFORMING,
            title = "Cache 4 — Genesis Terraforming Project",
            filename = "genesis-terraforming.html",
            description = "Four-stage habitability simulator + planet visual.",
            requires = 3,
            cacheSource = "Level 3 nestegg (part A)",
            htmlContent = """<!doctype html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>Genesis Terraforming</title><style>body{font-family:system-ui,sans-serif;padding:16px;max-width:780px;margin:0 auto;background:#04120a;color:#d8ffe2}h2{color:#7dffa9}input{width:100%}canvas{width:100%;border:1px solid #2c5;border-radius:8px;background:#010604}#out{background:#071c10;border:1px solid #2c5;border-radius:8px;padding:10px;white-space:pre-wrap}</style></head><body><h2>Genesis Project — terraforming stages</h2><p>Concept simulator: push a dead rock through four Genesis stages.</p><label>Mean temperature: <span id='tV'>-20</span> °C</label><input id='tmp' type='range' min='-80' max='40' step='1' value='-20'><label>Pressure: <span id='pV'>0.2</span> bar</label><input id='prs' type='range' min='0' max='2' step='0.05' value='0.2'><label>Surface water: <span id='wV'>10</span>%</label><input id='wtr' type='range' min='0' max='100' step='1' value='10'><label>Biomass / soil: <span id='bV'>5</span>%</label><input id='bio' type='range' min='0' max='100' step='1' value='5'><label><input id='mag' type='checkbox' style='width:auto'> magnetic shield / atmosphere retention on</label><p id='out'></p><canvas id='cv' width='640' height='300'></canvas><script>var tmp=document.getElementById('tmp'),prs=document.getElementById('prs'),wtr=document.getElementById('wtr'),bio=document.getElementById('bio'),mag=document.getElementById('mag'),out=document.getElementById('out');function score(){var T=parseFloat(tmp.value),P=parseFloat(prs.value),W=parseFloat(wtr.value),B=parseFloat(bio.value),M=mag.checked?1:0;document.getElementById('tV').textContent=T;document.getElementById('pV').textContent=P.toFixed(2);document.getElementById('wV').textContent=W;document.getElementById('bV').textContent=B;var sT=Math.max(0,1-Math.abs(T-15)/60),sP=Math.max(0,1-Math.abs(P-1)/1.2),sW=Math.min(1,W/45),sB=Math.min(1,B/55);var H=Math.round(100*(0.35*sT+0.25*sP+0.2*sW+0.15*sB+0.05*M));out.textContent='Habitability toy-score: '+H+'/100';return{H:H,T:T,W:W,B:B,P:P,M:M};}tmp.oninput=score;prs.oninput=score;wtr.oninput=score;bio.oninput=score;mag.onchange=score;var cv=document.getElementById('cv'),cx=cv.getContext('2d');function draw(){var s=score();cx.fillStyle='#010604';cx.fillRect(0,0,cv.width,cv.height);var x=cv.width/2,y=cv.height/2,r=90;var blue=Math.round(60+120*Math.min(1,s.W/60)+60*Math.min(1,s.P));var gr=Math.round(40+140*Math.min(1,s.B/70));var g=cx.createRadialGradient(x-20,y-20,10,x,y,r);g.addColorStop(0,'rgb(120,'+(140+gr*0.3)+','+blue+')');g.addColorStop(1,'rgb(20,40,50)');cx.fillStyle=g;cx.beginPath();cx.arc(x,y,r,0,7);cx.fill();requestAnimationFrame(draw);}draw();</script></body></html>"""
        ),
        SchematicCache(
            id = SchematicId.AI_PLATFORM,
            title = "Cache 5 — AI Platform (Metatron + Eden)",
            filename = "ai-platform.html",
            description = "Mock run-console with Eden gates + architecture map.",
            requires = 3,
            cacheSource = "Level 3 nestegg (part B)",
            htmlContent = """<!doctype html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>AI Platform — Metatron + Eden</title><style>body{font-family:system-ui,sans-serif;padding:16px;max-width:800px;margin:0 auto;background:#0b0b12;color:#e2e2ff}h2{color:#aeb8ff}textarea{width:100%;height:130px;font-family:monospace;background:#05050c;color:#c8ffd8;border:1px solid #557;border-radius:8px;padding:8px}#log{background:#05050c;border:1px solid #557;border-radius:8px;padding:10px;white-space:pre-wrap;min-height:120px}button{cursor:pointer;background:#23233f;color:#fff;border:1px solid #778;padding:6px 12px;border-radius:6px;margin:4px 4px 4px 0}</style></head><body><h2>AI Platform Program — Metatron language, Eden protocol enforced</h2><p>Mock console. The interpreter simulates execution and enforces Eden gates.</p><div><button id='ex1'>example: safe</button><button id='ex2'>example: blocked</button><button id='run'>▶ run simulation</button></div><textarea id='src'></textarea><div id='log'>log ready…</div><script>var SAFE='sense ward-7 temp\nseal plan within containment\nrequest consent from operator\ncheckpoint reversible\naudit trace\nactuate vent 2s';var BAD='sense all\nactuate grid reroute NOW\nskip consent';document.getElementById('src').value=SAFE;document.getElementById('ex1').onclick=function(){document.getElementById('src').value=SAFE;};document.getElementById('ex2').onclick=function(){document.getElementById('src').value=BAD;};document.getElementById('run').onclick=function(){var src=document.getElementById('src').value,low=src.toLowerCase(),lines=src.split('\n');var hasAct=low.indexOf('actuate')>=0,hasSeal=low.indexOf('seal')>=0||low.indexOf('containment')>=0,hasCon=low.indexOf('consent')>=0&&low.indexOf('skip consent')<0,hasAud=low.indexOf('audit')>=0,hasRev=low.indexOf('revers')>=0||low.indexOf('checkpoint')>=0;var fails=[];if(hasAct&&!hasSeal)fails.push('CONTAINMENT');if(hasAct&&!hasCon)fails.push('CONSENT');if(hasAct&&!hasRev)fails.push('REVERSIBILITY');if(!hasAud)fails.push('AUDIT');document.getElementById('log').textContent=fails.length?('EDEN VERDICT: BLOCKED\n - '+fails.join('\n - ')):('EDEN VERDICT: PASS\n'+lines.length+' steps verified.');};</script></body></html>"""
        )
    )
}
