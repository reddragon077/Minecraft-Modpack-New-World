import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

/**
 * New World material library. Run only during packaging, never on the game thread.
 * Draw in a 256-unit square. Metal grain is bounded and periodic. No external images or fonts.
 */
public final class ShipFinishes {
    static final int INK=0x0a1826, AQUA=0x62f6ea, AMBER=0xffb44c, ICE=0xe3f7ff, BLUE=0x82cbff;
    static final int[] COLORS={0x3c9cdb,0xe76225,0x75c7e0,0xd3a974,0x9959d0,0x27b99f};
    static final double TAU=PI*2;
    static Path root;
    static int files;

    // A raw RGB value has an implicit opaque alpha. Only the pixel writer handles transparency.
    static int clamp(double x){return (int)max(0,min(255,x+.5));}
    static int rgb(double r,double g,double b){return clamp(r)<<16|clamp(g)<<8|clamp(b);}
    static int alpha(int c,int a){return a<<24|c&0xffffff;}
    static int tone(int c,double b){return rgb((c>>16&255)+b,(c>>8&255)+b,(c&255)+b);}
    static int mix(int a,int b,double t){
        t=max(0,min(1,t));
        return rgb((a>>16&255)*(1-t)+(b>>16&255)*t,(a>>8&255)*(1-t)+(b>>8&255)*t,(a&255)*(1-t)+(b&255)*t);
    }
    static double wave(double x){return cos(x*TAU/256);}
    static double grain(double x,double y){
        return .74*wave(y*53)+.48*wave(y*95+x)+.45*wave(x*63+y*83)+.28*wave(y*27-x*3);
    }
    static double satin(double x,double y){
        return grain(x,y)*.58+.92*wave(x+y)+1.08*wave(x-y)+.36*wave(2*x+y);
    }
    static BufferedImage blank(int n){return new BufferedImage(n,n,BufferedImage.TYPE_INT_ARGB);}
    static void save(String name,BufferedImage image)throws IOException{
        Path path=root.resolve(name+".png");
        Files.createDirectories(path.getParent());
        if(!ImageIO.write(image,"png",path.toFile()))throw new IOException(name);
        files++;
    }
    static final String CORE="newworldcore/textures/block/", DEC=CORE+"decor/", IND=CORE+"industrial/",
        OLD="newworldmatrix/textures/block/", NORMAL="newworldshipdecor/textures/block/";
    static Graphics2D pen(BufferedImage b){
        var g=b.createGraphics();
        g.scale(b.getWidth()/256.,b.getHeight()/256.);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_PURE);
        return g;
    }
    static void fill(Graphics2D g,int c,double x,double y,double w,double h,double radius){
        g.setColor(new Color(c));g.fill(new RoundRectangle2D.Double(x,y,w,h,radius,radius));
    }
    static void stroke(Graphics2D g,int c,double width){
        g.setColor(new Color(c));g.setStroke(new BasicStroke((float)width,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
    }
    static void line(Graphics2D g,int c,double w,double... xy){
        var path=new Path2D.Double();path.moveTo(xy[0],xy[1]);
        for(int j=2;j<xy.length;j+=2)path.lineTo(xy[j],xy[j+1]);
        stroke(g,c,w);g.draw(path);
    }
    static void ring(Graphics2D g,int c,double w,double x,double y,double r){
        stroke(g,c,w);g.draw(new Ellipse2D.Double(x-r,y-r,r*2,r*2));
    }
    static void disk(Graphics2D g,int c,double x,double y,double r){
        g.setColor(new Color(c));g.fill(new Ellipse2D.Double(x-r,y-r,r*2,r*2));
    }
    static void bolt(Graphics2D g,int c,double x,double y,double r){
        disk(g,tone(c,34),x,y+.16*r,r);
        disk(g,mix(c,INK,.75),x,y,r);
        disk(g,tone(c,9),x,y,.72*r);
        for(int i=0;i<6;i++){
            double a=i*PI/3;
            line(g,mix(c,INK,.64),r*.32,x,y,x+.28*r*cos(a),y+.28*r*sin(a));
        }
    }
    record Skin(String name,int body,int rim,int light,int alpha,int radius){}
    static final Skin[] SKINS={
        new Skin("ayaz",0xe4ebef,0x8097a3,0x49dacd,255,19),
        new Skin("yorunge",0x343e5b,0x657995,0xb4a0ff,255,27),
        new Skin("koz",0x4f4948,0xba7447,0xffad45,255,14),
        new Skin("glass",0x314865,0x8ca4ba,0x77e5ff,91,13),
        new Skin("ship_wall_panel",0x233c48,0x617384,0x68eddf,255,18),
        new Skin("ship_ceiling_panel",0x38454b,0x82919f,0xdffffe,255,16),
        new Skin("ship_floor_panel",0x344652,0x63788a,0x80eae0,255,12),
        new Skin("ship_floor_grate",0x475160,0x8998a9,0xeab96b,255,10),
        new Skin("ship_hull_light",0xcbd2d6,0x8192a1,0xc6faff,255,26),
        new Skin("ship_hull_dark",0x283445,0x667790,0x80d2fc,255,26),
        new Skin("ship_service_panel",0x455664,0x92a6ac,AMBER,255,15),
        new Skin("ship_window",0x81afbe,0xb0bdc0,ICE,52,16),
        new Skin("fe_matrix_glass",0xbd393c,0xb64e50,0xff7573,76,18),
        new Skin("warp_matrix_glass",0x90aabf,0xabb9cc,ICE,76,18),
        new Skin("engine_room_glass",0xd68745,0xad7654,AMBER,76,18),
        new Skin("fe_matrix_wall",0x32333a,0x884649,0xff3f43,255,21),
        new Skin("warp_matrix_wall",0x2a3040,0x8094aa,ICE,255,21),
        new Skin("engine_room_wall",0x484449,0xab8064,AMBER,255,21)
    };
    // The return and the outer corner have the same cross-section as the straight-edge rail.
    static double distance(int m,int radius,double x,double y){
        if(m==16){
            double u=min(x,256-x),v=min(y,256-y);
            return hypot(max(u,v),max(0,min(u,v)-2));
        }
        double horizontal=min((m&8)==0?x:512,(m&2)==0?256-x:512);
        double vertical=min((m&1)==0?y:512,(m&4)==0?256-y:512);
        if(horizontal>=radius||vertical>=radius)return min(horizontal,vertical);
        return radius-hypot(radius-horizontal,radius-vertical);
    }
    static int surface(Skin s,int m,double x,double y,int base){
        double d=distance(m,s.radius,x,y);
        boolean glass=s.alpha<255;
        boolean cinder=s.name.equals("koz");
        double scale=cinder?1.42:glass?.87:1;
        d/=scale;
        if(d>59)return base;
        double sheen=satin(x,y),spark=1.6*sheen;
        int rim=s.rim,shadow=mix(INK,s.body,.14);
        int body=tone(base,-22*exp(-max(0,d-16)/12));
        if(d>16){
            if(cinder && d<22)body=mix(body,rim,.54*exp(-pow((d-19)/.92,2)));
            return alpha(body,glass?clamp(s.alpha+70*exp(-(d-16)/6)):255);
        }
        int c;
        if(d<1.8)c=shadow;
        else if(d<3.3)c=tone(rim,39+spark);
        else if(d<8)c=tone(rim,12-6*(d-3)+spark);
        else if(d<11)c=tone(shadow,sheen);
        else if(d<13)c=tone(rim,-26+spark);
        else if(d<14.5)c=tone(s.body,31+spark);
        else c=tone(s.body,-9+spark);
        if(d>8.6 && d<10.2 && (cinder||s.name.endsWith("_wall")))c=mix(s.light,rim,cinder?.3:.05);
        return alpha(c,255);
    }
    static BufferedImage substrate(Skin s,int n){
        var b=blank(n);
        for(int j=0;j<n;j++)for(int i=0;i<n;i++){
            double x=(i+.5)*256/n,y=(j+.5)*256/n;
            int c=tone(s.body,.49*satin(x,y));
            if(s.alpha<255)c=tone(c,5*wave(x+y)+2*wave(2*x+2*y));
            if(s.name.equals("ship_service_panel")){
                double h=y%128;
                if(h<3 || h>121)c=mix(s.body,INK,.63);
                else if(h<5 || h>119)c=tone(c,26);
                else if(h>=59 && h<68)c=0x386972;
            }
            if(s.name.equals("ship_floor_grate")){
                double dx=(x+(int)(y/32)%2*16)%32-16,dy=y%32-16;
                double r=hypot(dx,max(0,abs(dy)-6));
                c=r<5?0x172330:r<7?tone(c,dy>0?32:-14):c;
            }
            b.setRGB(i,j,alpha(c,s.alpha));
        }
        return b;
    }
    static BufferedImage panel(Skin s,int mask,BufferedImage field){
        int n=field.getWidth();
        if(mask==15)return field;
        var b=blank(n);
        for(int j=0;j<n;j++)for(int i=0;i<n;i++){
            int color=field.getRGB(i,j);
            // Subpixel coverage on the curved bevels, while the broad centre stays quiet.
            double x=(i+.5)*256/n,y=(j+.5)*256/n;
            if(distance(mask,s.radius,x,y)>92){b.setRGB(i,j,color);continue;}
            int r=0,g=0,blue=0,a=0;
            double step=64./n;
            for(int dy=-1;dy<=1;dy+=2)for(int dx=-1;dx<=1;dx+=2){
                int c=surface(s,mask,x+dx*step,y+dy*step,color);
                r+=c>>16&255;g+=c>>8&255;blue+=c&255;a+=c>>>24;
            }
            b.setRGB(i,j,alpha(rgb(r*.25,g*.25,blue*.25),(a+2)/4));
        }
        if(mask==16)return b;
        var g=pen(b);
        for(int j=0;j<4;j++){
            if((mask&((1<<j)|(1<<((j+3)%4))))==0){
                boolean dark=s.name.equals("koz");
                int k=dark?26:18;
                if(s.alpha==255)bolt(g,s.rim,k+3,k+3,dark?5:3.2);
                // Small alignment keys only at actual corners, never on a joined edge.
                int y=dark?10:6;
                fill(g,mix(s.rim,INK,.62),30,y-3,48,6,3);
                fill(g,s.light,32,y-1.55,29,3.1,2);
                for(int t=0;t<3;t++)line(g,s.rim,1.8,65+t*4,y+1,66+t*4,y-1);
                if(dark)for(int t=0;t<5;t++)line(g,t<3?s.rim:tone(s.rim,-34),2,31+t*5,25,34+t*5,22);
            }
            g.rotate(PI/2,128,128);
        }
        g.dispose();
        return b;
    }
    static void surfaces()throws IOException{
        for(int i=0;i<SKINS.length;i++){
            var s=SKINS[i];
            var base=substrate(s,i<4?256:128);
            var tiles=new BufferedImage[17];
            for(int m=0;m<=16;m++){
                var tile=tiles[m]=panel(s,m,base);
                String prefix=DEC+"skin_"+s.name+"_"+String.format(Locale.ROOT,"%02d",m);
                if(m<16 && i>=4 && i<15){
                    String file=(i<10?NORMAL+s.name+"_normal":OLD+s.name);
                    prefix=file+String.format(Locale.ROOT,"_ctm_%02x",m);
                }
                save(prefix,tile);
                // Old stairs and slabs inherit this base sprite. Their faces must stay unframed.
                if(i>=4 && m==(i>=5 && i<=7?15:0))save(OLD+s.name,tile);
            }
            validate(s.name,tiles);
        }
    }
    static void validate(String name,BufferedImage[] tiles){
        int n=tiles[0].getWidth();
        for(int i=0;i<16;i++)for(int j=0;j<16;j++)for(int k=0;k<n;k++){
            if((i&2)!=0 && (j&8)!=0 && (i&5)==(j&5))
                compare(name,tiles[i].getRGB(n-1,k),tiles[j].getRGB(0,k));
            if((i&4)!=0 && (j&1)!=0 && (i&10)==(j&10))
                compare(name,tiles[i].getRGB(k,n-1),tiles[j].getRGB(k,0));
        }
        for(int k=0;k<n/2;k++){
            compare(name,tiles[16].getRGB(0,k),tiles[14].getRGB(n-1,k));
            compare(name,tiles[16].getRGB(k,0),tiles[7].getRGB(k,n-1));
            compare(name,tiles[16].getRGB(n/2,k),tiles[15].getRGB(n/2,k));
        }
    }
    static void compare(String name,int a,int b){
        for(int i=0;i<32;i+=8)if(abs((a>>>i&255)-(b>>>i&255))>8)
            throw new IllegalStateException(name+" seam "+Integer.toHexString(a)+" / "+Integer.toHexString(b));
    }
    static final Map<String,Integer> METALS=Map.ofEntries(
        Map.entry("pearl",0xe1e9ee),Map.entry("chalk",0xb5c4cf),Map.entry("steel",0x657385),
        Map.entry("iron",0x71635c),Map.entry("forge",0x454345),Map.entry("copper",0xc87541),
        Map.entry("titanium",0xa3b1c3),Map.entry("navy",0x35405d),Map.entry("inset",0x141d2b),
        Map.entry("night",0x1b2439),Map.entry("pad",0x364055),Map.entry("rubber",0x161b28),
        Map.entry("safety",0xeaa742),Map.entry("crimson",0xb33732),Map.entry("wood",0xa16739),
        Map.entry("charcoal",0x364353),Map.entry("alloy",0x8798a8),Map.entry("carbon",0x303b4a),
        Map.entry("seal",0x151c26),Map.entry("porcelain",0xdde5ec),Map.entry("latch",0xe49630),
        Map.entry("upholstery",0x1c4953),Map.entry("bronze",0xb86e46));
    static BufferedImage sheet(String name,boolean lip){
        var b=blank(256);
        int c=METALS.get(name);
        boolean soft=name.equals("pad")||name.equals("upholstery"),wood=name.equals("wood");
        for(int y=0;y<256;y++)for(int x=0;x<256;x++){
            double u=x+.5,v=y+.5,d=min(min(u,v),min(256-u,256-v));
            double shine=1.6*satin(u,v)+1.8*wave(v);
            if(soft)shine=3*wave((u+v)*61)+3*wave((u-v)*46)-28*exp(-d/18);
            if(wood)shine+=3*wave(v*9+wave(u)*9)+3*wave(46*v+21*wave(u));
            if(lip){
                shine+= (d==u||d==v?1:-1)*17*exp(-abs(d-4)/2.4);
                if(d<2)shine-=31;
                if(d>6&&d<13)shine-=7*exp(-(d-6)/3);
            }
            b.setRGB(x,y,alpha(tone(c,shine),255));
        }
        if(soft){
            var g=pen(b);
            for(int i=0;i<2;i++){
                line(g,tone(c,-15),4,19,0,19,256);
                for(int j=3;j<256;j+=10)line(g,tone(c,30),1.5,22,j,22,j+5);
                g.rotate(PI,128,128);
            }
            g.dispose();
        }
        return b;
    }
    static BufferedImage led(int c,boolean vertical){
        var b=blank(128);
        for(int i=0;i<128;i++)for(int j=0;j<128;j++){
            double a=(j+.5)/128;
            double beam=sin(PI*a);
            int core=mix(tone(c,-61*(1-beam)),ICE,.42*pow(beam,7));
            b.setRGB(vertical?j:i,vertical?i:j,alpha(core,255));
        }
        return b;
    }
    static BufferedImage stripes(boolean copper){
        var b=sheet(copper?"forge":"rubber",false);
        var g=pen(b);
        g.setColor(new Color(copper?0xd07943:0xffb735));
        int y=copper?100:0,h=copper?56:256;
        for(int i=-128;i<=256;i+=64)g.fillPolygon(new int[]{i,i+31,i+31+h/2,i+h/2},new int[]{y+h,y+h,y,y},4);
        if(copper)for(int j:new int[]{94,162})line(g,0x996544,2,0,j,256,j);
        g.dispose();
        return b;
    }
    static BufferedImage glass(String name){
        var b=blank(256);
        int a=switch(name){case "clear"->31;case "smoke"->96;default->176;};
        int c=name.equals("smoke")?0x364d6c:0xb2d6e5;
        for(int i=0;i<256;i++)for(int j=0;j<256;j++){
            double d=min(min(i,j),min(255-i,255-j))+.5;
            double l=i+.54*j;
            double f=18*exp(-pow((l-125)/37,2))+9*exp(-pow((l-178)/8,2));
            b.setRGB(i,j,alpha(tone(c,f+2*satin(i,j)+25*exp(-d/3)),clamp(a+f+72*exp(-d/4))));
        }
        return b;
    }
    static void decor()throws IOException{
        for(String name:"pearl chalk steel iron forge copper titanium navy inset night pad rubber safety crimson wood charcoal".split(" "))
            save(DEC+name,sheet(name,false));
        for(String name:"pearl navy steel iron".split(" "))save(DEC+name+"_face",sheet(name,true));
        for(String name:new String[]{"iron","copper"}){
            var b=sheet(name,true);var g=pen(b);
            bolt(g,METALS.get(name),128,128,82);
            g.dispose();save(DEC+name+"_bolt",b);
        }
        for(String name:new String[]{"smoke","clear","frosted"})save(DEC+name,glass(name));
        for(String name:new String[]{"ice","uv"}){
            var straight=led(name.equals("ice")?0x21edff:0x9875ff,false);
            for(int mask=1;mask<16;mask++){
                var centre=blank(128);
                for(int y=0;y<128;y++)for(int x=0;x<128;x++){
                    // Closest distance to a lit half-axis. Match the profile of every incoming strip.
                    double u=x-63.5,v=y-63.5,d=hypot(u,v);
                    if((mask&(v<0?1:4))!=0)d=min(d,abs(u));
                    if((mask&(u<0?8:2))!=0)d=min(d,abs(v));
                    centre.setRGB(x,y,straight.getRGB(0,min(127,(int)(64+d))));
                }
                save(DEC+"joint_"+name+"_"+mask,centre);
            }
        }
        Map.of("ice",0x21edff,"amber",0xffac37,"uv",0x9875ff,"milk",0xffedd6,
            "indigo",0x598eff,"bud",0x98d344,"scarlet",0xff3b2d,"teal",AQUA)
            .forEach((k,v)->writeLight(DEC+k,v));
        save(DEC+"stripe",stripes(false));
        save(DEC+"forge_hazard",stripes(true));
        var wedge=sheet("pearl",false);
        for(int y=0;y<256;y++)for(int x=0;x<256;x++){
            if(y<x)wedge.setRGB(x,y,0);
            else if(y-x<5)wedge.setRGB(x,y,0xff8197a6);
        }
        save(DEC+"pearl_triangle",wedge);
        var arrows=blank(256);
        var g=pen(arrows);
        for(int h:new int[]{73,137})line(g,ICE,19,61,h+42,128,h,195,h+42);
        g.dispose();save(DEC+"chevrons",arrows);
        for(int j=0;j<2;j++){
            var b=blank(256);g=pen(b);
            fill(g,j==0?0x341f25:0xb92020,0,0,256,256,0);
            ring(g,j==0?0x90514a:0xff9671,6,128,128,104);
            if(j==0)line(g,0xb66252,19,78,128,178,128);
            else for(int k:new int[]{-1,1})line(g,0xffebbc,15,128-46*k,82,128+46*k,174);
            g.dispose();save(DEC+(j==0?"alarm_off":"alarm_on"),b);
        }
        var damage=sheet("iron",true);
        for(int y=0;y<256;y++)for(int x=0;x<256;x++){
            double d=abs(y-245+x*.89+8*wave(6*x)+3*wave(x*13)+grain(x,y)*2);
            int c=mix(0x1b1314,0xb56732,exp(-pow((d-24)/7,2)));
            damage.setRGB(x,y,alpha(mix(c,damage.getRGB(x,y),(d-27)/34),255));
        }
        save(DEC+"burn",damage);
        for(int i=0;i<6;i++){
            var crystal=blank(128);
            for(int x=0;x<128;x++)for(int y=0;y<128;y++){
                double u=x/128.,v=y/128.;
                double h=35*exp(-pow((u-.24)*9,2))+25*(1-v)-15*u;
                h+=u>.55+.27*v?-26:u<.31-.16*v?17:0;
                crystal.setRGB(x,y,alpha(tone(COLORS[i],h),255));
            }
            save(DEC+"gem"+i,crystal);
            save(DEC+"planet"+i,globe(i,false,false));
            save(DEC+"orbit"+i,globe(i,true,false));
            save(DEC+"direction"+i,sign(i));
        }
        save(DEC+"keys",display("keys"));save(DEC+"diag",display("radar"));
    }
    static void writeLight(String path,int color){
        try{save(path,led(color,false));}catch(IOException e){throw new java.io.UncheckedIOException(e);}
    }
    // Analytic relief shaded on a sphere with a thin atmosphere and a day/night terminator.
    static BufferedImage globe(int i,boolean orbit,boolean hologram){
        var b=blank(256);var g=pen(b);
        if(!hologram){
            g.setPaint(new GradientPaint(0,0,new Color(0x132943),198,220,new Color(0x050d1c)));
            g.fillRect(0,0,256,256);
            Random stars=new Random(731+i);
            for(int j=0;j<225;j++)disk(g,mix(0x335778,ICE,stars.nextDouble()*.7),
                stars.nextDouble()*256,stars.nextDouble()*256,.26+stars.nextDouble()*.83);
        }
        int sea=COLORS[i],land=new int[]{0x77b994,0xffc354,0xd7f5ff,0xecc486,0xff9ac9,0xa3eaa1}[i];
        for(int y=0;y<256;y++)for(int x=0;x<256;x++){
            double u=(x-127.5)/92,v=(y-127.5)/92,r=hypot(u,v);
            if(r>1){
                if(!hologram)b.setRGB(x,y,alpha(mix(b.getRGB(x,y),sea,.63*exp((1-r)*12)),255));
                continue;
            }
            double w=sqrt(1-r*r),t=atan2(u,w)+i*3.1,l=asin(v),sun=-.62*u-.48*v+.5*w;
            double h=sin(t*7+2*sin(l*6))+cos(9*l-t*2)+.62*sin(19*l+14*t)+.34*cos(29*t-21*l)
                +.25*cos(51*l+26*t)+.15*cos(88*t-64*l)+.07*grain(x,y);
            if(i>=3)h=.6*h+sin(22*l+cos(t*5)+.2*cos(52*l));
            int c=mix(sea,land,(h-.36)*2);
            if(i==0||i==2)c=mix(c,ICE,(abs(v)-.77)*5+.15*h);
            double clouds=sin(t*11+l*22+sin(l*19)+.45*h)+.35*wave(19*y-3*x);
            c=mix(c,ICE,(clouds-.86)*.76);
            c=mix(0x0c1731,tone(c,h*9),.16+.86*min(1,max(0,sun+.15)));
            c=mix(c,mix(ICE,sea,.24),pow(r,13)*(.41+.4*sun));
            if(orbit||hologram){
                if(abs(sin(t*12))<.045||abs(sin(10*l))<.054)c=mix(c,ICE,.42);
                if(hologram)c=mix(c,AQUA,.31);
            }
            b.setRGB(x,y,alpha(c,255));
        }
        ring(g,mix(sea,ICE,.38),1.5,128,128,92);
        if(orbit||hologram){
            g.rotate(-.4,128,128);stroke(g,ICE,1.8);
            g.draw(new Arc2D.Double(2,98,252,60,158,225,Arc2D.OPEN));
            disk(g,AMBER,42,150,4);
        }else{
            for(int j=0;j<4;j++){line(g,0x6b98ae,1,11,24,11,11,24,11);g.rotate(PI/2,128,128);}
            for(int j=0;j<6;j++)fill(g,j==i?ICE:0x385475,96+11*j,237,8,3,1);
        }
        g.dispose();return b;
    }
    // Seven segments give the same deck numbers even on a headless server with no fonts installed.
    static BufferedImage sign(int i){
        int c=new int[]{AQUA,AMBER,0xb293ff}[i/2];
        var b=sheet("inset",false);var g=pen(b);
        g.scale(1,2);
        for(int j=0;j<2;j++){
            int x=18+j*39;
            int code=j==0?119:new int[]{91,79,6}[i/2];
            for(int k=0;k<7;k++)if((code&(1<<k))!=0){
                if(k%3==0)line(g,ICE,5,x+2,34+k*10,x+24,34+k*10);
                else{
                    int dx=x+(k<3?26:0),dy=k==1||k==5?37:67;
                    line(g,ICE,5,dx,dy,dx,dy+24);
                }
            }
        }
        if(i%2==1)g.rotate(PI,127,64);
        line(g,ICE,6,102,64,153,64);line(g,ICE,6,134,44,154,64,134,84);
        if(i%2==1)g.rotate(-PI,127,64);
        fill(g,c,177,24,65,80,8);
        if(i<2){line(g,INK,10,210,44,210,84);line(g,INK,10,190,64,230,64);}
        else if(i<4)for(int x=195;x<230;x+=14)line(g,INK,7,x,48,x,80);
        else line(g,INK,6,190,86,209,42,229,86,209,76,190,86);
        g.dispose();return b;
    }
    // Short engraved legends. Use strokes instead of a build-machine dependent font.
    static void legend(Graphics2D g,String text,int c,int x,int y,double scale){
        var transform=g.getTransform();g.translate(x,y);g.scale(scale,scale);
        for(char letter:text.toCharArray()){
            String lines=switch(letter){
                case 'A'->"0602204266 0444";
                case 'B'->"060030412304 23453606";
                case 'C'->"401001051646";
                case 'D'->"06002042442606";
                case 'E'->"40000646 0333";
                case 'F'->"06000040 0333";
                case 'I'->"0040 2026 0646";
                case 'K'->"0006 400346";
                case 'L'->"000646";
                case 'M'->"0600234046";
                case 'N'->"06004640";
                case 'O','0'->"0130414536160501";
                case 'P'->"06003041423303";
                case 'R'->"06003041423303 2346";
                case 'S'->"40100102133344453606";
                case 'T'->"0040 2026";
                case 'U'->"000516364540";
                case 'V'->"0003264340";
                case 'W'->"0006234640";
                case 'Y'->"002340 2326";
                case 'Z'->"00400646";
                case '-'->"0343";
                case '/'->"0640";
                case '7'->"004016";
                default->"";
            };
            if(!lines.isEmpty())for(String path:lines.split(" ")){
                double[] coords=path.chars().mapToDouble(i->i-'0').toArray();
                line(g,c,.88,coords);
            }
            g.translate(6.45,0);
        }
        g.setTransform(transform);
    }
    static BufferedImage display(String mode){
        var b=sheet("inset",false);var g=pen(b);
        int c=AQUA;
        fill(g,0x2a4f63,4,4,248,248,12);
        fill(g,0x091b2b,6,6,244,244,10);
        for(int j=0;j<4;j++){line(g,c,2.5,5,25,5,12,11,5,29,5);g.rotate(PI/2,128,128);}
        String text=switch(mode){
            case "pulse"->"REVIR";case "strata"->"KAZI";case "refit"->"BAKIM";case "galley"->"OCAK";
            case "sky"->"ROTA";case "radar","back"->"RADAR";case "analysis"->"TARAMA";default->"KONTROL";
        };
        legend(g,"NW / "+text,ICE,20,20,1.87);
        for(int i=0;i<7;i++)fill(g,i<4?c:0x396575,187+i*7,21,4,11,1);
        line(g,0x436576,1.4,16,43,240,43);
        for(int i=0;i<11;i++)line(g,0x244456,1,18+22*i,54,18+22*i,217);
        for(int i=0;i<9;i++)line(g,0x244456,1,18,55+i*20,238,55+i*20);
        switch(mode){
            case "radar","back","refit"->{
                int x=105,y=136;
                for(int r:new int[]{20,39,58,76})ring(g,0x397889,1.6,x,y,r);
                for(int j=0;j<48;j++){
                    double a=j*PI/24;
                    int r=j%4==0?70:74;
                    line(g,c,1.4,x+r*cos(a),y+r*sin(a),x+79*cos(a),y+79*sin(a));
                }
                if(mode.equals("refit")){
                    for(int j=0;j<8;j++){
                        double a=j*PI/4;
                        line(g,AMBER,7,x+47*cos(a),y+47*sin(a),x+62*cos(a),y+62*sin(a));
                    }
                    ring(g,ICE,4,x,y,27);
                }else{
                    for(int i=0;i<50;i++){
                        double a=i*.018-1.72;
                        line(g,mix(0x103643,0x219c94,i/49.),2,x,y,x+68*cos(a),y+68*sin(a));
                    }
                    line(g,c,2,x,y,x+47,y-51);
                    for(int i=0;i<4;i++){
                        double a=i*2.2+.35;
                        disk(g,i==1?AMBER:ICE,x+(30+i*8)*cos(a),y+(30+i*8)*sin(a),3.6);
                    }
                }
                for(int j=0;j<8;j++)fill(g,j==4?AMBER:c,197,66+j*19,14+(j*11)%23,6,2);
            }
            case "galley"->{
                for(int x:new int[]{70,185})for(int j=0;j<5;j++)
                    ring(g,x<128?AMBER:BLUE,3,x,134,12+j*9);
                for(int j=0;j<13;j++)fill(g,j<6?AMBER:BLUE,25+j*16,204,11,7,2);
            }
            case "sky"->{
                for(int i=0;i<3;i++){
                    stroke(g,0x498397,1.5);
                    g.draw(new Ellipse2D.Double(96-37*i,110-19*i,62+74*i,45+38*i));
                }
                disk(g,AMBER,127,132,14);
                disk(g,BLUE,180,160,8);disk(g,c,37,101,6);
                line(g,ICE,1.3,37,101,61,180,118,185,180,160);
            }
            case "pulse"->{
                for(int i:new int[]{20,126})line(g,c,3,i,137,i+16,137,i+23,128,i+30,137,i+40,137,
                    i+46,165,i+54,74,i+64,188,i+70,137,i+78,130,i+86,137,i+106,137);
                line(g,ICE,4,200,196,219,196);line(g,ICE,4,209,186,209,206);
            }
            case "keys"->{
                for(int i=0;i<8;i++){
                    fill(g,0x183f4c,22,60+i*20,160,10,3);
                    fill(g,i==4?AMBER:AQUA,22,60+i*20,48+(i*87)%114,10,3);
                    fill(g,i==4?AMBER:ICE,201,60+i*20,33,10,4);
                }
            }
            default->{
                for(int x=20;x<237;x++){
                    if(mode.equals("strata"))for(int j=0;j<4;j++){
                        double h=176-j*28+13*sin(x*.049+j)+9*cos(x*.065);
                        line(g,mix(AMBER,0x413949,j*.22),1.2,x,h,x,h+41);
                    }else{
                        double h=196-115*exp(-pow((x-73)/7.,2))-65*exp(-pow((x-145)/11.,2))-16*pow(cos(x*.13),4);
                        line(g,0x145663,1.2,x,h,x,211);line(g,c,2,x,h,x,h+5);
                    }
                }
                line(g,ICE,1.7,73,56,73,214);disk(g,AMBER,73,73,5);
            }
        }
        for(int j=0;j<26;j++)line(g,j%5==0?ICE:0x558298,2,24+j*8,228,24+j*8,231+(j%5==0?4:0));
        g.dispose();return b;
    }
    static BufferedImage instrument(String key){
        var b=sheet("carbon",true);var g=pen(b);
        int c=key.equals("mining_terminal")?AMBER:key.equals("structure_radar")?BLUE:AQUA;
        for(int x:new int[]{12,218}){
            fill(g,0x151e2b,x,18,26,219,7);
            fill(g,0xa4afba,x+1,18,24,216,7);
            line(g,0xe7eaef,2,x+4,23,x+4,227);
            for(int y:new int[]{33,218})bolt(g,0x697989,x+13,y,7);
        }
        String text=switch(key){
            case "structure_radar"->"RADAR";case "mining_terminal"->"KAZI";
            case "navigation_terminal"->"SEYIR";case "archive_console"->"ARSIV";
            case "research_console"->"LAB";default->"NW";
        };
        fill(g,0x788ea0,48,36,160,122,13);fill(g,INK,50,38,156,119,12);
        fill(g,0x123249,56,45,144,103,10);
        legend(g,text,ICE,132-text.length()*13,74,4);
        fill(g,c,83,118,90,4,3);
        for(int i=0;i<12;i++){fill(g,INK,53+i*13,180,7,39,4);fill(g,0x637077,53+i*13,215,7,2,1);}
        g.dispose();return b;
    }
    static BufferedImage fitting(String key){
        var b=switch(key){
            case "optical","wheat1","wheat2","wheat3"->blank(256);
            case "head"->sheet("porcelain",true);
            case "pot"->sheet("titanium",true);
            default->sheet("carbon",true);
        };
        var g=pen(b);
        switch(key){
            case "head","mask"->{
                for(int x:new int[]{18,238})for(int y:new int[]{18,238})bolt(g,0x7a8592,x,y,8);
                if(key.equals("head")){
                    legend(g,"NW-07",0x455764,36,50,3.6);
                    for(int i=0;i<9;i++)line(g,0x405566,i%2+1,165+i*5,49,165+i*5,76);
                    fill(g,INK,34,188,83,9,5);
                }else{
                    fill(g,INK,32,33,192,92,7);
                    for(int i=0;i<6;i++)fill(g,i<4?AQUA:0x344859,41+30*i,46,24,64,5);
                    legend(g,"SU",AQUA,44,156,3);legend(g,"FILTRE",ICE,44,189,3);
                }
            }
            case "vent"->{
                for(int y=17;y<=220;y+=26){
                    fill(g,INK,14,y,228,19,6);
                    line(g,0x7d9099,3,17,y+17,239,y+17);
                    line(g,0x39424b,2,19,y+11,237,y+11);
                }
            }
            case "ceramic"->{
                for(int i=0;i<6;i++){
                    ring(g,0xa3371d,10,128,128,18+17*i);
                    ring(g,0xffb85c,3.5,128,128,18+17*i);
                }
            }
            case "keys"->{
                for(int i=0;i<5;i++)for(int j=0;j<8;j++){
                    int x=10+30*j,y=12+47*i;
                    fill(g,INK,x,y,26,42,4);
                    fill(g,0x4c5b67,x,y,26,36,4);
                    line(g,0x89969e,2,x+2,y+2,x+23,y+2);
                    line(g,j==7?AMBER:ICE,3,x+8,y+16,x+17,y+16);
                }
            }
            case "knuckle"->{
                for(int r:new int[]{122,110,94,69,59,35,25})disk(g,switch(r){
                    case 122,94,59->0x9eadbe;case 25->AMBER;default->INK;},128,128,r);
                for(int x:new int[]{60,196})for(int y:new int[]{60,196})bolt(g,0x8396a7,x,y,11);
            }
            case "optical"->{
                stroke(g,AQUA,4);g.draw(new RoundRectangle2D.Double(4,4,248,248,8,8));
                for(int i=0;i<4;i++){
                    line(g,ICE,3,13,32,13,13,32,13);
                    for(int j=0;j<11;j++)line(g,AQUA,1.8,13,51+j*15,16+j%2*3,51+j*15);
                    g.rotate(PI/2,128,128);
                }
            }
            case "pot"->{
                for(int x:new int[]{68,188})for(int y:new int[]{68,188}){
                    disk(g,INK,x,y,55);disk(g,0x7d908f,x,y,50);disk(g,0x242f32,x,y,46);disk(g,0x4d382a,x,y,36);
                    for(int i=0;i<60;i++)disk(g,tone(0x705137,24*sin(i)),x+29*sin(i)*cos(4*i),y+29*cos(i),2);
                }
            }
            case "ore","pipe"->{
                for(int x=0;x<256;x++)for(int y=0;y<256;y++){
                    double d=abs(wave(3*x+2*y+16*wave(3*y)+6*wave(7*x+6*y)+2*grain(x,y)));
                    int c=key.equals("pipe")?mix(0x195976,AQUA,pow(sin((x+.5)*PI/128),10)):
                        tone(mix(0x415160,0xd59057,1.42-d*6),3*grain(x,y));
                    b.setRGB(x,y,alpha(c,255));
                }
            }
            case "wheat1","wheat2","wheat3"->{
                int s=key.charAt(5)-'1',c=new int[]{0x37955c,0x68a643,0xc59c42}[s];
                for(int j=0;j<19;j++){
                    int x=(int)(127+83*sin(2*j)),y=(int)(62+28*cos(j*.7)),t=tone(c,23*sin(j));
                    line(g,t,4,128,256,104+x*.32,150,x,y);
                    for(int a:new int[]{-1,1}){
                        for(int r=0;r<3;r++)line(g,tone(t,14),5,x,y+53+r*19,x+a*32,y+23+r*19);
                        if(s==2)for(int r=0;r<5;r++)line(g,tone(t,34),7,x,y+10*r,x+11*a,y+10*r-12);
                    }
                }
            }
            default->throw new IllegalArgumentException(key);
        }
        g.dispose();return b;
    }
    static void equipment()throws IOException{
        var kit=new HashMap<String,BufferedImage>();
        for(String k:"seal carbon alloy titanium porcelain latch crimson bronze upholstery".split(" "))kit.put(k,sheet(k,false));
        for(String k:"head vent keys knuckle optical ore pipe mask ceramic pot wheat1 wheat2 wheat3".split(" "))kit.put(k,fitting(k));
        for(String k:"back analysis sky pulse galley radar strata refit".split(" "))kit.put(k,display(k));
        for(String k:"mining_terminal navigation_terminal structure_radar research_console archive_console service".split(" "))
            kit.put(k,instrument(k));
        kit.put("stripes",stripes(false));kit.put("projection",globe(0,false,true));
        Map.of("aqua",AQUA,"white",ICE,"heat",AMBER,"violet",0xaa88ff,"leaf",0x9ce88b,"blue",BLUE)
            .forEach((k,v)->kit.put(k,led(v,false)));
        for(var e:kit.entrySet())save(IND+e.getKey(),e.getValue());
        var atlas=blank(1024);var g=atlas.createGraphics();
        var metals="seal carbon alloy titanium porcelain latch crimson bronze vent knuckle stripes keys".split(" ");
        for(int i=0;i<16;i++){
            var b=i<12?kit.get(metals[i]):led(new int[]{AQUA,0x9954ff,0xff8920,0xf9322c}[i-12],true);
            g.drawImage(b,i%4*256,i/4*256,256,256,null);
        }
        g.dispose();save("newworldcore/textures/entity/matrix_metals",atlas);
    }
    static void legacy()throws IOException{
        // Preserve the old red / white / amber room markings for players navigating the original ship.
        for(String room:new String[]{"fe_matrix","warp_matrix","engine_room"}){
            int c=room.equals("fe_matrix")?0xff4641:room.equals("warp_matrix")?ICE:AMBER;
            var monitor=sheet("carbon",true);
            var g=pen(monitor);
            fill(g,0x0a111a,10,10,236,236,20);
            fill(g,tone(c,-58),19,19,218,218,16);
            fill(g,0x0b151e,23,23,210,210,11);
            for(int x:new int[]{11,245})for(int y:new int[]{11,245})bolt(g,0x8e9dab,x,y,6);
            for(int i=0;i<3;i++)fill(g,c,37,39+i*9,75-i*12,4,2);
            for(int i=0;i<6;i++)fill(g,i>3?0x435365:c,151+i*12,39,8,14,1);
            for(int i=0;i<5;i++)line(g,0x243a49,1.6,36,85+20*i,220,85+20*i);
            double[] path={38,151,69,121,96,144,139,97,176,125,216,78};
            line(g,c,4,path);
            for(int i=0;i<path.length;i+=2)disk(g,ICE,path[i],path[i+1],5);
            for(int i=0;i<19;i++)fill(g,i<12?c:0x354456,38+i*9.6,190,6,19,2);
            g.dispose();save(OLD+room+"_display",monitor);
            var door=blank(512);g=pen(door);
            g.scale(.5,.5);
            for(int j=0;j<2;j++){
                g.drawImage(sheet("charcoal",false),0,j*256,null);
                fill(g,INK,4,j*256,18,256,0);
                fill(g,0x677683,5,j*256,8,256,0);
            }
            for(int j=0;j<2;j++){
                int x=j*125;
                fill(g,INK,x+23,12,96,488,17);
                fill(g,0x657586,x+25,14,92,484,14);
                fill(g,0x202c39,x+28,17,86,477,12);
                for(int y:new int[]{28,485})bolt(g,0x96a7b8,x+72,y,6);
                if(room.equals("fe_matrix")){
                    fill(g,INK,x+53,99,34,132,6);
                    fill(g,c,x+59,109,22,112,5);
                    line(g,0xffada1,3,x+63,116,x+63,212);
                }else if(room.equals("warp_matrix")){
                    line(g,c,6,x+40,206,x+72,116,x+103,206);
                    line(g,0x8693a2,2,x+58,206,x+72,164,x+85,206);
                }else for(int k=0;k<9;k++){
                    fill(g,INK,x+41,72+k*15,62,9,3);
                    line(g,k==0?c:0x5a6270,2,x+42,83+k*15,x+102,83+k*15);
                }
                for(int k=0;k<3;k++)line(g,c,4,x+50+17*k,426,x+62+17*k,406);
            }
            fill(g,INK,119,0,18,512,0);fill(g,c,125,0,6,512,0);
            g.dispose();
            save(OLD+room+"_door_top",door.getSubimage(0,0,256,256));
            save(OLD+room+"_door_bottom",door.getSubimage(0,256,256,256));
            save(OLD+room+"_door",door.getSubimage(0,0,256,256));
        }
        var b=sheet("seal",true);
        var g=pen(b);
        fill(g,0x496078,9,9,238,238,18);
        fill(g,0x0b2131,14,14,228,228,16);
        for(int j=0;j<4;j++){
            bolt(g,0x8ea8b3,27,27,8);
            line(g,0x6beadf,3,97,24,159,24);g.rotate(PI/2,128,128);
        }
        for(int i=0;i<10;i++)fill(g,mix(0x104052,0xc2ffff,i/9.),36+i*4,36+i*4,184-i*8,184-i*8,10);
        for(int i=0;i<6;i++){
            line(g,0x76c2cc,2,74,79+i*19,182,79+i*19);
            line(g,0x76c2cc,2,79+i*19,74,79+i*19,182);
        }
        g.dispose();save(OLD+"ship_light_panel",b);
        for(String key:new String[]{"ship_trim","ship_pillar"}){
            b=sheet("seal",false);g=pen(b);
            if(key.equals("ship_pillar"))g.rotate(PI/2,128,128);
            for(int i=0;i<2;i++){
                fill(g,0x475765,0,0,256,26,0);
                line(g,0x718792,2,0,22,256,22);
                fill(g,0x284052,0,45,256,4,0);
                g.rotate(PI,128,128);
            }
            fill(g,0x347884,0,120,256,16,0);fill(g,0x92e2e3,0,126,256,4,0);
            g.dispose();save(OLD+key,b);
        }
        save(OLD+"ship_warning_panel",stripes(false));
    }
    static void fieldKit() throws IOException {
        var flask=blank(64);
        var f=pen(flask);
        fill(f,INK,79,14,98,63,17);fill(f,0x7191a7,86,20,84,38,9);
        for(int x=94;x<170;x+=14)line(f,0x243e52,6,x,24,x,46);
        fill(f,AQUA,88,51,80,7,3);
        fill(f,INK,43,62,170,180,49);fill(f,0x9cb9c7,49,68,158,168,48);
        fill(f,0x244457,57,78,142,150,32);fill(f,INK,68,87,120,129,28);
        var drop=new Path2D.Double();drop.moveTo(128,95);drop.curveTo(114,121,92,141,92,159);
        drop.curveTo(92,209,164,209,164,159);drop.curveTo(164,141,142,121,128,95);
        f.setColor(new Color(0x34caff));f.fill(drop);line(f,ICE,8,108,166,112,174,121,179);
        for(int j=0;j<4;j++)fill(f,AQUA,173,108+j*23,8,16,3);
        f.dispose();save("newworldcore/textures/item/field_canteen",flask);
        String[] ids={"carbon_filter","thermal_liner","gravity_anchor","pressure_filter","dose_meter","inertial_frame"};
        int[] edge={AQUA,0xff9362,0x90baff,0x73d4fe,0xffcd4d,0xcd98ff};
        for(int i=0;i<ids.length;i++){
            var b=blank(64);var g=pen(b);
            int c=edge[i];
            // Brushed casing, pin header and keyed insert.
            fill(g,0x091421,34,17,188,222,45);
            fill(g,0x91b1c8,40,23,176,208,37);
            fill(g,0x2f4a61,45,31,166,195,29);
            fill(g,INK,54,40,148,165,25);
            line(g,c,9,83,31,173,31);
            for(int j=0;j<5;j++)fill(g,0xf4ba65,78+22*j,214,12,22,3);
            if(i==0||i==3){
                for(int j=-1;j<=1;j+=2){
                    int x=128+32*j;
                    fill(g,c,x-24,67,48,109,18);
                    for(int k=0;k<5;k++)line(g,0x19415a,9,x-21,84+18*k,x+21,84+18*k);
                }
                if(i==3){fill(g,0xd2edf7,79,96,98,50,16);line(g,INK,9,111,121,145,121);line(g,INK,9,128,104,128,138);}
            }else if(i==1){
                for(int x=84;x<=172;x+=44){
                    var wave=new Path2D.Double();wave.moveTo(x,178);
                    wave.curveTo(x+51,137,x-44,97,x+4,63);stroke(g,x<120?BLUE:c,17);g.draw(wave);
                }
            }else if(i==4){
                g.setColor(new Color(c));g.fillOval(64,58,128,128);
                g.setColor(new Color(INK));
                for(int j=0;j<3;j++)g.fillArc(71,65,114,114,60+120*j,60);
                g.setColor(new Color(c));g.fillOval(104,98,48,48);
                g.setColor(new Color(INK));g.fillOval(114,108,28,28);
            }else{
                stroke(g,c,10);
                for(int k=0;k<(i==2?2:3);k++){
                    g.drawOval(69,95,118,54);g.rotate(i==2?PI/2:PI/3,128,122);
                }
                g.setColor(new Color(ICE));g.fillOval(114,108,28,28);
            }
            g.dispose();save("newworldcore/textures/item/"+ids[i],b);
        }
    }
    /** Supersampled visor glyphs. The client only blits the resulting sprites. */
    static void visor() throws IOException {
        for(String name:new String[]{"health","bolt","water","food","temp","target","alert","slot","selected","flask","empty","mask","clock"}){
            var b=blank(64);var g=pen(b);
            int teal=0x70fadb,cyan=0x52dbff,yellow=0xffd469;
            switch(name){
                case "health" -> {fill(g,teal,96,24,64,208,8);fill(g,teal,24,96,208,64,8);}
                case "bolt" -> {
                    g.setColor(new Color(0xcca8ff));
                    g.fillPolygon(new int[]{113,211,147,213,60,109,42},new int[]{17,17,99,99,244,144,144},7);
                }
                case "water" -> {
                    var drop=new Path2D.Double();drop.moveTo(128,9);drop.curveTo(115,50,44,102,44,157);
                    drop.curveTo(44,268,212,268,212,157);drop.curveTo(212,103,141,50,128,9);
                    g.setColor(new Color(cyan));g.fill(drop);line(g,0x137594,13,70,163,79,183,98,199,122,205);
                }
                case "food" -> {
                    for(int x=30;x<130;x+=43)line(g,yellow,19,x,26,x,97,73,127,73,226);
                    fill(g,yellow,162,18,62,115,60);line(g,yellow,24,193,75,193,226);
                }
                case "temp" -> {
                    fill(g,teal,88,8,80,196,80);disk(g,teal,128,179,66);
                    fill(g,INK,104,25,48,159,46);disk(g,INK,128,179,50);
                    line(g,teal,18,128,91,128,174);disk(g,teal,128,179,32);
                    for(int i=0;i<3;i++)line(g,teal,10,181,42+i*28,204,42+i*28);
                }
                case "target" -> {line(g,teal,27,128,18,235,128,128,238,21,128,128,18);disk(g,teal,128,128,23);}
                case "clock" -> {ring(g,ICE,20,128,128,102);line(g,ICE,20,128,66,128,128,178,154);}
                case "mask" -> {
                    line(g,yellow,18,41,133,41,83,69,37,128,17,187,37,215,83,215,133);
                    line(g,yellow,18,65,89,107,104,97,125,78,121,65,89);
                    line(g,yellow,18,191,89,149,104,159,125,178,121,191,89);
                    for(int x:new int[]{51,205})ring(g,yellow,18,x,171,32);
                    ring(g,yellow,20,128,191,38);
                    disk(g,yellow,128,191,13);
                }
                case "alert" -> {line(g,0xff9565,20,128,20,239,222,17,222,128,20);line(g,0xff9565,24,128,95,128,142);disk(g,0xff9565,128,184,13);}
                case "flask","empty" -> {
                    line(g,name.equals("empty")?0x54717d:cyan,21,95,25,161,25,161,94,197,133,197,224,59,224,59,133,95,94,95,25);
                    if(name.equals("flask"))fill(g,cyan,60,128,136,98,12);
                }
                default -> {
                    boolean selected=name.equals("selected");
                    var poly=new Polygon(new int[]{7,39,217,249,249,217,39,7},new int[]{39,7,7,39,217,249,249,217},8);
                    g.setColor(new Color(selected?0xdf103836:0xc008141b,true));g.fill(poly);
                    stroke(g,selected?teal:0x89a6aa,selected?13:6);g.draw(poly);
                    if(selected)line(g,ICE,8,83,9,172,9);
                }
            }
            g.dispose();save("newworldcore/textures/gui/nano/"+name,b);
        }
    }
    static void galley()throws IOException{
        int ink=0x102537,steel=0x385366,light=0xbae0e7,mint=0x55efd2,ice=0xecf7eb;
        String[] names={"bridge_sandwich","watch_stew","hydro_salad","crew_breakfast","nursery_soup",
            "vitamin_mix","trail_bar","field_ration","soy_bean","cultured_protein","nano_meal"};
        for(int n=0;n<names.length;n++){
            var b=blank(64);var g=pen(b);
            switch(n){
                case 0 -> {
                    g.rotate(-.32,128,128);
                    fill(g,ink,21,51,214,158,68);
                    fill(g,0xb9652b,30,134,196,64,55);
                    line(g,0xfb9652,30,40,147,213,147);
                    for(int i=0;i<7;i++)disk(g,i%2==0?0xbde659:0x72be47,39+i*29,124,19);
                    fill(g,0xe59443,30,57,196,66,52);
                    fill(g,0xffd388,37,60,182,46,41);
                    for(int i=0;i<4;i++)line(g,ice,8,65+36*i,84,77+36*i,78);
                }
                case 1,2,4 -> {
                    int c=n==2?0x478733:n==1?0x9a3925:0xe49135;
                    fill(g,ink,29,94,198,132,96);fill(g,steel,40,115,176,99,81);
                    line(g,mint,9,85,193,171,193);
                    g.setColor(new Color(light));g.fillOval(14,41,228,123);
                    g.setColor(new Color(c));g.fillOval(23,49,210,102);
                    for(int j=0;j<12;j++){
                        int x=56+j%4*40+j/4*7,y=65+30*(j/4);
                        disk(g,(j%3==0)?0x9cdc51:(j%3==1)?(n==2?0xf3483e:0xffdc87):c,x,y,n==2?21:14);
                        line(g,j%2==0?0x45ac58:0xffebbf,7,x,y-5,x+10,y-10);
                    }
                }
                case 3,7 -> {
                    g.rotate(-.24,128,128);
                    fill(g,ink,20,36,216,184,26);fill(g,light,28,44,200,168,20);
                    fill(g,steel,40,54,104,147,16);fill(g,ink,153,54,64,147,16);
                    for(int j=0;j<3;j++)fill(g,new int[]{0x8ebd42,0xff9f43,0xc05029}[j],161,63+45*j,49,36,12);
                    if(n==3){disk(g,ice,92,121,47);disk(g,0xffaf21,92,121,25);}
                    else{fill(g,0x386275,45,59,94,138,12);line(g,mint,14,64,122,118,122);line(g,mint,14,91,95,91,150);}
                }
                case 5,10 -> {
                    g.rotate(.48,128,128);
                    int c=n==5?0xff8236:0x4be9e4;
                    fill(g,ink,62,40,132,192,47);fill(g,light,71,56,114,164,30);
                    fill(g,c,80,93,96,118,24);fill(g,steel,75,19,106,53,15);
                    fill(g,c,80,28,96,14,8);line(g,ice,11,94,89,94,165);
                    line(g,ink,13,119,148,157,148);line(g,ink,13,138,129,138,167);
                }
                case 6,9 -> {
                    g.rotate(.63,128,128);
                    fill(g,ink,60,19,136,216,18);fill(g,n==6?0xd58a3b:0xe07765,68,27,120,190,18);
                    for(int i=0;i<9;i++)fill(g,i%3==1?0xb74637:0xffda9d,79+i%3*33,42+i/3*28,24,16,9);
                    fill(g,steel,51,118,154,112,10);fill(g,n==6?0xffcb58:mint,51,119,154,20,4);
                    for(int i=0;i<3;i++)line(g,ice,11,87+i*30,197,108+i*30,162);
                }
                case 8 -> {
                    g.rotate(-.56,128,128);
                    fill(g,ink,26,61,204,134,115);fill(g,0x699134,36,70,184,115,105);
                    fill(g,0xc8e965,42,71,166,87,86);line(g,0x485d26,14,93,134,126,146,158,136);
                    line(g,ice,11,78,103,102,94);
                }
            }
            g.dispose();save("newworldcore/textures/item/"+names[n],b);
        }
    }
    public static void main(String[] args)throws IOException{
        root=Path.of(args[0],"assets");
        surfaces();decor();equipment();legacy();fieldKit();visor();galley();
        System.out.println("Generated "+files+" ship maps. Seam checks passed for "+SKINS.length+" finishes.");
    }
}
