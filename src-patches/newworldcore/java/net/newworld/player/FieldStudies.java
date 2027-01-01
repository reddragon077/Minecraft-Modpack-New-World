package net.newworld.player;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import static net.newworld.player.ChapterOne.*;
import static net.newworld.player.Research.Study;

/** Data upgrades use an explicit lab action, so copper still prints power boards by default. */
final class FieldStudies {
    static final List<Study> ALL=List.of(
            new Study("water_loop","Arıtma",120,25000,"",0),
            new Study("two_clocks","İki saat",180,75000,"",0),
            new Study("gas_probe","Gaz sondası",180,50000,"",0),
            new Study("heat_curve","Isı eğrisi",300,200000,"",0));
    static final String[] INPUT={"minecraft:coal","minecraft:paper","minecraft:copper_ingot","minecraft:glass"};
    static final String[] MATERIAL={"Kömür","Kâğıt","Bakır külçesi","Cam"};
    static final String[] NEED={"Güç + su örneği","Güç + iki makara","S1 + S2 + ilk döküm","Sonda + eşleme + kuyu"};
    static final String[] EFFECT={"Pompada matara dolumu","Arşivde saat eşleme","Kuyuda gaz ölçümü","Köz hesabı ve ısı koruması"};
    static boolean accepts(String id){return List.of(INPUT).contains(id);}
    static boolean ready(ServerPlayer p,int i){
        if(!done(p,"grid")||!done(p,"echo_data"))return false;
        return switch(i){
            case 0 -> done(p,"pump_sample");
            case 1 -> done(p,"relay_tapes");
            case 2 -> done(p,"water_loop")&&done(p,"two_clocks")&&done(p,"metals")&&done(p,"casting");
            case 3 -> done(p,"gas_probe")&&done(p,"time_shift")&&done(p,"well_trace");
            default -> false;
        };
    }
    static String begin(ServerPlayer p,StationSlots tray,int i){
        Study s=ALL.get(i);
        if(done(p,s.node()))return "İnceleme zaten tamamlandı.";
        if(!ready(p,i))return "Ön koşul • "+NEED[i];
        if(!INPUT[i].equals(StationMenu.key(tray.input())))return "Girdi • "+MATERIAL[i];
        return Research.begin(p,tray,s.node());
    }
    static boolean canCalculate(ServerPlayer p){
        return done(p,"heat_curve")||done(p,"jump_calc")||done(p,"route_koz")||done(p,"arrived_koz");
    }
}
