import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarFile;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public final class NewWorldClassPatcher {
    private record Target(String helperOwner, String helperName, String helperDescriptor, int returnOpcode) {}

    private static final Map<String, Map<String, Target>> TARGETS = new HashMap<>();
    private static final String RADAR_UI_OWNER = "net/newworld/navigation/Navigation0510RadarDualMode";
    private static final String RADAR_OVERLAY_NAME = "renderFilterOverlay";
    private static final String RADAR_OVERLAY_BASE_NAME = "renderFilterOverlay0592Base";
    private static final String RADAR_OVERLAY_DESC = "(Ljava/lang/Object;Ljava/lang/Object;IILnet/newworld/navigation/Navigation0510RadarDualMode$FilterState;)V";
    private static final String ROOM_PROTECTION_OWNER = "net/newworld/core/RoomProtectionManager";
    private static final String EMERGENCY_POLICY_OWNER = "net/newworld/network/EmergencyPowerPolicy";
    private static final String REPLICATION_OWNER = "net/newworld/mining/ReplicationFeedRuntime";
    private static final String NAVIGATION_UPGRADE_OWNER = "net/newworld/navigation/NavigationUpgradeRuntime";
    private static final String GEOLOGY_UI_OWNER = "net/newworld/navigation/Navigation0559SingleOwnerRadarUi";
    private static final String TRUE_SINGLE_GEOLOGY_UI_OWNER = "net/newworld/navigation/Navigation0561TrueSingleRadarUi";
    private static final String GEOLOGY_ANALYSIS_UI_OWNER = "net/newworld/navigation/Navigation0558UnifiedRadarUi";
    private static final String GEOLOGY_TIMED_OWNER = "net/newworld/navigation/Navigation0540GeologyTimedScan";
    private static final String GEOLOGY_SCAN_OWNER = "net/newworld/navigation/Navigation0520GeologyScanRuntime";
    private static final String GEOLOGY_CLIENT_STATE_OWNER = "net/newworld/navigation/Navigation0520GeologyClientState";
    private static final String PLAYER_SURVEY_BRIDGE_OWNER = "net/newworld/player/PlayerFieldSurvey0504Bridge";
    private static final String DISCOVERY_DATA_OWNER = "net/newworld/navigation/NavigationDiscoverySavedData";
    private static final String DISCOVERY_VALUE_OWNER = "net/newworld/navigation/NavigationDiscoverySavedData$Discovery";
    private static final String DISCOVERY_META_OWNER = "net/newworld/navigation/Navigation0510DiscoveryMeta";
    private static final String FE_DATA_OWNER = "net/newworld/core/LongFESavedData";
    private static final String WAYPOINT_FIX = "net/newworld/navigation/Navigation0694WaypointFix";
    private static final String TARGET_FIX_OWNER = "net/newworld/navigation/Navigation0471gFix";
    private static final String ROUTE_OWNER = "net/newworld/navigation/Navigation0472ServerRoute";
    private static final String TERMINAL_OWNER = "net/newworld/navigation/Navigation0550TerminalV2";
    private static final String MINING_PHASE = "net/newworld/mining/MiningPhaseRuntime";
    private static final String MINING_DATA = "net/newworld/mining/MiningPhaseSavedData";
    private static final String MINING_STATE = MINING_DATA + "$State";
    private static final String MINING_YIELD = "net/newworld/player/MiningYield0701";

    static {
        add("net/newworld/core/FETierDisplay", "scanClientRoom(Lnet/newworld/core/RoomType;)[[I",
                "net/newworld/core/MatrixDisplayScan", "scan", "(Lnet/newworld/core/RoomType;)[[I", Opcodes.ARETURN);
        add(TARGET_FIX_OWNER, "allMethods(Ljava/lang/Class;)Ljava/util/List;",
                "net/newworld/core/MethodIndex", "hierarchy", "(Ljava/lang/Class;)Ljava/util/List;", Opcodes.ARETURN);
        add("net/newworld/navigation/Navigation0533GeologyGameEvents", "onChunkLoad(Lnet/neoforged/neoforge/event/level/ChunkEvent$Load;)V",
                "net/newworld/player/DepositRuntime", "generate", "(Ljava/lang/Object;)V", Opcodes.RETURN);
        add("net/newworld/navigation/Navigation0475RadarFilteX", "scanOneTile(Ljava/lang/Object;)V",
                "net/newworld/navigation/Navigation0581DynamicStructureScanner", "scanOneTile", "(Ljava/lang/Object;)V", Opcodes.RETURN);
        add("net/newworld/navigation/Navigation0475RadarFilteX", "prepareClassification(Ljava/lang/Object;)V",
                "net/newworld/navigation/Navigation0581DynamicStructureScanner", "prepareClassification", "(Ljava/lang/Object;)V", Opcodes.RETURN);
        add("net/newworld/player/PlayerFieldSurvey0503Fix", "scanStructures(Ljava/lang/Object;)V",
                "net/newworld/player/PlayerFieldSurvey0581Fix", "scanStructures", "(Ljava/lang/Object;)V", Opcodes.RETURN);
        add("net/newworld/player/PlayerFieldSurveyRuntime", "handle(Ljava/lang/Object;I)V",
                "net/newworld/player/PlayerFieldSurvey0620Dispatcher", "handle", "(Ljava/lang/Object;I)V", Opcodes.RETURN);
        add("net/newworld/player/PlayerFieldSurvey0504Bridge", "updateClientStatus(I)V",
                "net/newworld/player/PlayerFieldSurvey0620ClientStatus", "update", "(I)V", Opcodes.RETURN);
        add("net/newworld/core/FETierRegistration", "findRegister(Ljava/lang/Class;)Ljava/lang/reflect/Method;",
                "net/newworld/core/FETierRegistration0581Fix", "findRegister", "(Ljava/lang/Class;)Ljava/lang/reflect/Method;", Opcodes.ARETURN);
        add("net/newworld/navigation/NavigationUpgradeRuntime", "scanRange(Ljava/lang/Object;)I",
                "net/newworld/config/NewWorldTuning", "navigationScanRange", "(Ljava/lang/Object;)I", Opcodes.IRETURN);
        add("net/newworld/navigation/NavigationUpgradeRuntime", "tilesPerBatch(Ljava/lang/Object;)I",
                "net/newworld/config/NewWorldTuning", "navigationTilesPerBatch", "(Ljava/lang/Object;)I", Opcodes.IRETURN);
        add("net/newworld/navigation/NavigationUpgradeRuntime", "classificationChunks(Ljava/lang/Object;)I",
                "net/newworld/config/NewWorldTuning", "navigationClassificationChunks", "(Ljava/lang/Object;)I", Opcodes.IRETURN);
        add("net/newworld/navigation/NavigationUpgradeRuntime", "classificationSq(Ljava/lang/Object;)J",
                "net/newworld/config/NewWorldTuning", "navigationClassificationSq", "(Ljava/lang/Object;)J", Opcodes.LRETURN);
        add("net/newworld/navigation/NavigationUpgradeRuntime", "efficiencyPercent(Ljava/lang/Object;)I",
                "net/newworld/config/NewWorldTuning", "navigationEfficiencyPercent", "(Ljava/lang/Object;)I", Opcodes.IRETURN);
        add("net/newworld/navigation/NavigationUpgradeRuntime", "cpuTimeMultiplier(Ljava/lang/Object;)D",
                "net/newworld/config/NewWorldTuning", "navigationCpuTimeMultiplier", "(Ljava/lang/Object;)D", Opcodes.DRETURN);
        add("net/newworld/navigation/NavigationUpgradeRuntime", "cpuPowerMultiplier(Ljava/lang/Object;)D",
                "net/newworld/config/NewWorldTuning", "navigationCpuPowerMultiplier", "(Ljava/lang/Object;)D", Opcodes.DRETURN);
        add("net/newworld/navigation/NavigationWorkloadRuntime", "radarFePerTile(Ljava/lang/Object;)J",
                "net/newworld/config/NewWorldTuning", "navigationRadarFePerTile", "(Ljava/lang/Object;)J", Opcodes.LRETURN);
        add("net/newworld/mining/MiningUpgradeRuntime", "scanProbes(Ljava/lang/Object;Ljava/lang/String;)I",
                "net/newworld/config/NewWorldTuning", "miningScanProbes", "(Ljava/lang/Object;Ljava/lang/String;)I", Opcodes.IRETURN);
        add("net/newworld/mining/MiningUpgradeRuntime", "mineInterval(Ljava/lang/Object;Ljava/lang/String;)J",
                "net/newworld/config/NewWorldTuning", "miningMineInterval", "(Ljava/lang/Object;Ljava/lang/String;)J", Opcodes.LRETURN);
        add("net/newworld/mining/MiningEnergyBalance", "energyCost(Ljava/lang/Object;Ljava/lang/String;)J",
                "net/newworld/config/NewWorldTuning", "miningEnergyCost", "(Ljava/lang/Object;Ljava/lang/String;)J", Opcodes.LRETURN);
        add("net/newworld/mining/MiningEnergyBalance", "efficiencyDisplay(I)J",
                "net/newworld/config/NewWorldTuning", "miningEfficiencyDisplay", "(I)J", Opcodes.LRETURN);
        add("net/newworld/core/FETierSupport", "energyCapacity(II)J",
                "net/newworld/config/NewWorldTuning", "feEnergyCapacity", "(II)J", Opcodes.LRETURN);
        add("net/newworld/core/FETierSupport", "transferLimit(II)J",
                "net/newworld/config/NewWorldTuning", "feTransferLimit", "(II)J", Opcodes.LRETURN);
        add("net/newworld/core/FETierSupport", "providerBonus(II)I",
                "net/newworld/config/NewWorldTuning", "feProviderBonus", "(II)I", Opcodes.IRETURN);
        add("net/newworld/core/MatrixTierSupport", "feWeight(I)I",
                "net/newworld/config/NewWorldTuning", "feTierWeight", "(I)I", Opcodes.IRETURN);
        add("net/newworld/core/MatrixTierSupport", "warpWeight(I)I",
                "net/newworld/config/NewWorldTuning", "warpTierWeight", "(I)I", Opcodes.IRETURN);
        add("net/newworld/core/WarpEnergySystem", "capacity(I)I",
                "net/newworld/config/NewWorldTuning", "warpCapacity", "(I)I", Opcodes.IRETURN);
        add("net/newworld/core/WarpEnergySystem", "fePerWe(I)I",
                "net/newworld/config/NewWorldTuning", "warpFePerWe", "(I)I", Opcodes.IRETURN);
        add("net/newworld/core/WarpEnergySystem", "maxProduction(II)I",
                "net/newworld/config/NewWorldTuning", "warpMaxProduction", "(II)I", Opcodes.IRETURN);
        add("net/newworld/core/ShipRoomRegistry", "warpCapacity(Ljava/lang/String;)I",
                "net/newworld/config/NewWorldTuning", "shipWarpCapacity", "(Ljava/lang/String;)I", Opcodes.IRETURN);
        add("net/newworld/core/ShipRoomRegistry", "maxRange(Ljava/lang/String;)I",
                "net/newworld/config/NewWorldTuning", "shipMaxRange", "(Ljava/lang/String;)I", Opcodes.IRETURN);
        add("net/newworld/navigation/Navigation0540GeologyTimedScan", "geologyEnergyCost(IIIII)J",
                "net/newworld/config/NewWorldTuning", "geologyEnergyCost", "(IIIII)J", Opcodes.LRETURN);
        add("net/newworld/navigation/Navigation0540GeologyTimedScan", "efficiencyPercent(I)I",
                "net/newworld/config/NewWorldTuning", "geologyEfficiencyPercent", "(I)I", Opcodes.IRETURN);
        add("net/newworld/navigation/Navigation0520GeologyClientState",
                "label(Lnet/newworld/navigation/Navigation0520GeologyClientState$Result;)Ljava/lang/String;",
                "net/newworld/navigation/Navigation0630GeologyAnalysis", "clientLabel",
                "(Ljava/lang/Object;)Ljava/lang/String;", Opcodes.ARETURN);
        add("net/newworld/navigation/Navigation0520GeologyClientState",
                "primary(Lnet/newworld/navigation/Navigation0520GeologyClientState$Result;)Ljava/lang/String;",
                "net/newworld/navigation/Navigation0630GeologyAnalysis", "clientPrimary",
                "(Ljava/lang/Object;)Ljava/lang/String;", Opcodes.ARETURN);
        add(GEOLOGY_ANALYSIS_UI_OWNER, "filtered(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;",
                "net/newworld/navigation/Navigation0630GeologyAnalysis", "clientFiltered",
                "(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;", Opcodes.ARETURN);
        add(GEOLOGY_ANALYSIS_UI_OWNER, "availableTypes()Ljava/util/List;",
                "net/newworld/navigation/Navigation0630GeologyAnalysis", "clientAvailableTypes",
                "()Ljava/util/List;", Opcodes.ARETURN);
        add(GEOLOGY_ANALYSIS_UI_OWNER, "filterSummary(Ljava/lang/Object;)Ljava/lang/String;",
                "net/newworld/navigation/Navigation0630GeologyAnalysis", "clientFilterSummary",
                "(Ljava/lang/Object;)Ljava/lang/String;", Opcodes.ARETURN);
        add(GEOLOGY_ANALYSIS_UI_OWNER, "labelForType(I)Ljava/lang/String;",
                "net/newworld/navigation/Navigation0630GeologyAnalysis", "clientLabelForType",
                "(I)Ljava/lang/String;", Opcodes.ARETURN);
        add("net/newworld/navigation/Navigation0553GeologySnapshot",
                "sendSnapshot(Ljava/lang/Object;Ljava/util/List;)V",
                "net/newworld/navigation/Navigation0630GeologyAnalysis", "sendSnapshot",
                "(Ljava/lang/Object;Ljava/util/List;)V", Opcodes.RETURN);
        add("net/newworld/network/UpgradeValues", "transferLimit(II)I",
                "net/newworld/config/NewWorldTuning", "networkNodeTransferLimit", "(II)I", Opcodes.IRETURN);
        add("net/newworld/network/UpgradeValues", "capacityLimit(II)I",
                "net/newworld/config/NewWorldTuning", "networkNodeCapacityLimit", "(II)I", Opcodes.IRETURN);
    }

    private NewWorldClassPatcher() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("Usage: NewWorldClassPatcher <baseline.jar> <payload-directory>");
        Path baseline = Path.of(args[0]);
        Path payload = Path.of(args[1]);
        Set<String> classNames = new HashSet<>(TARGETS.keySet());
        classNames.add("net/newworld/navigation/NavigationGuiBootstrap$NavigationContainer");
        classNames.add("net/newworld/navigation/NavigationGuiBootstrap$LockedChestMenu");
        classNames.add(MINING_PHASE); classNames.add(MINING_DATA); classNames.add(MINING_STATE);
        classNames.add(FE_DATA_OWNER);
        classNames.add("net/newworld/core/NewWorldCore");
        classNames.add(TARGET_FIX_OWNER);
        classNames.add(ROUTE_OWNER);
        classNames.add("net/newworld/navigation/Navigation0473HopAutopilot");
        classNames.add(TERMINAL_OWNER);
        classNames.add(RADAR_UI_OWNER);
        classNames.add(ROOM_PROTECTION_OWNER);
        classNames.add(EMERGENCY_POLICY_OWNER);
        classNames.add(REPLICATION_OWNER);
        for(String name:MINING_SWITCH.keySet())classNames.add("net/newworld/mining/"+name);
        classNames.add(GEOLOGY_UI_OWNER);
        classNames.add(TRUE_SINGLE_GEOLOGY_UI_OWNER);
        classNames.add("net/newworld/player/PlayerShipClientEvents");
        classNames.add(DISCOVERY_DATA_OWNER);
        classNames.add(DISCOVERY_VALUE_OWNER);
        classNames.add(DISCOVERY_META_OWNER);
        classNames.add(GEOLOGY_SCAN_OWNER);
        TABLETS.forEach(n->classNames.add("net/newworld/"+n));
        SKINS.forEach(n->classNames.add("net/newworld/"+n));
        try (JarFile jar = new JarFile(baseline.toFile())) {
            for (String className : classNames) {
                String entryName = className + ".class";
                var entry = jar.getJarEntry(entryName);
                if (entry == null) throw new IOException("Missing baseline class: " + entryName);
                byte[] original;
                try (InputStream input = jar.getInputStream(entry)) {
                    original = input.readAllBytes();
                }
                byte[] patched = patch(className, original);
                Path output = payload.resolve(entryName.replace('/', java.io.File.separatorChar));
                Files.createDirectories(output.getParent());
                Files.write(output, patched);
            }
        }
    }

    // The baseline JAR supplies these client screens. Keep slot coordinates and button callbacks.
    private static final String FRAME="net/newworld/player/TabletFrame";
    private static final String CLIENT_SCREEN="Lnet/minecraft/client/gui/screens/Screen;";
    private static final String GRAPHICS="Lnet/minecraft/client/gui/GuiGraphics;";
    private static final Set<String> TABLETS=Set.of("core/RoomControllerScreen","network/FENetworkNodeScreen");
    private static final Set<String> SKINS=Set.of("navigation/NavigationScreenBase","navigation/Navigation0510RadarDualMode",
            "navigation/Navigation0561TrueSingleRadarUi","navigation/Navigation0550TerminalV2","navigation/Navigation0558UnifiedRadarUi",
            "navigation/Navigation0511GeologyLayoutFix","navigation/NavigationUpgradeRuntime",
            "network/UpgradeHomeRenderer","network/UpgradeStatisticsRenderer","network/UpgradeSettingsRenderer",
            "core/FETierOverlay","core/FEStorageOverviewOverlay","core/WarpEnergyScreenOverlay");
    private static void tabletSkin(ClassNode node,boolean terminal){
        int renders=0;
        boolean room=node.name.endsWith("/RoomControllerScreen");
        if(room){
            inheritedPointer(node,"mouseClicked","(DDI)Z");
            inheritedPointer(node,"mouseReleased","(DDI)Z");
            inheritedPointer(node,"mouseDragged","(DDIDD)Z");
        }
        for(MethodNode m:node.methods){
            // Only display helpers see translated text. Never rewrite a status, filter key or packet.
            if((m.name.equals("draw") || m.name.equals("drawCentered") || m.name.equals("drawRight"))
                    && (m.desc.equals("("+GRAPHICS+"Ljava/lang/String;III)V") && (m.access&Opcodes.ACC_STATIC)==0
                    || (m.desc.equals("(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;III)V")
                        || m.desc.equals("("+GRAPHICS+"Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)V"))
                        && (m.access&Opcodes.ACC_STATIC)!=0)){
                InsnList display=new InsnList();
                display.add(new VarInsnNode(Opcodes.ALOAD,2));
                display.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"net/newworld/player/PanelText","label",
                        "(Ljava/lang/String;)Ljava/lang/String;",false));
                display.add(new VarInsnNode(Opcodes.ASTORE,2));
                m.instructions.insert(display);
            }
            boolean render=terminal && m.name.equals("render") && m.desc.equals("("+GRAPHICS+"IIF)V");
            for(AbstractInsnNode insn:m.instructions.toArray()){
                if(insn instanceof LdcInsnNode ldc && ldc.cst instanceof Integer c)ldc.cst=switch(c){
                    case 0xF00A1020,0xF00B1324,0xF010151C,0xF0101620,0xFF090F1E,0xFF07131F,0xFF080E1B -> 0xFF07141E;
                    case 0xFF10171D,0xFF0C162A,0xFF101A33,0xFF0B1B28,0xFF0B1621,0xFF0A1D2A,0xFF0C1218,0xFF0C131C -> 0xFF0A1C27;
                    case 0xFF101B35,0xFF131D25,0xFF0E202B,0xFF102832,0xFF10212A,0xFF152432,0xF0111923 -> 0xFF102632;
                    case 0xFF283B61,0xFF243752,0xFF243858,0xFF283541,0xFF263745,0xFF183541 -> 0xFF254654;
                    case 0xFF2BD9FF,0xFF19DAF2,0xFF2AB6C9,0xFF0AF1FF -> 0xFF63EBD1;
                    case 0xFFE8EDF7,0xFFEAF2FF,0xFFE8F1F4,0xFFF0F5F5,0xFFF0F4F8,0xFFE8EDF2 -> 0xFFE3F5FA;
                    case 0xFFAAB4C8,0xFF8390A8,0xFF8498A3,0xFF7895A0,0xFF7E93A1,0xFF8493A0,0xFFAAC0C8 -> 0xFF99B6C2;
                    case 0xFF55FF88,0xFF57FF9A,0xFF57E8A1,0xFF62F28B -> 0xFF83E7AC;
                    case 0xFFFF5261,0xFFFF5263,0xFFFF6666 -> 0xFFFF8880;
                    default -> c;
                };
                if(insn instanceof LdcInsnNode ldc && ldc.cst instanceof String t)ldc.cst=switch(t){
                    case "NEW WORLD CORE v0.5.48.4","NEW WORLD CORE v0.5.48.5" -> "TANIK";
                    case "NEW WORLD // NAVIGATION TERMINAL" -> "TANIK   /   SEYİR TERMİNALİ";
                    case "NEW WORLD // STRUCTURE RADAR" -> "TANIK   /   YAPI RADARI";
                    case "NEW WORLD // ROUTE CALCULATION COMPUTER" -> "TANIK   /   ROTA BİLGİSAYARI";
                    case "NEARBY STRUCTURE + GEOLOGICAL DETECTION SYSTEM" -> "Yapılar ve maden yatakları";
                    case "DISCOVERY DATABASE // STRUCTURES + GEOLOGY ROUTING" -> "Keşif kayıtları ve hedef seçimi";
                    default -> t;
                };
                if(terminal && insn instanceof MethodInsnNode call && call.owner.equals("net/minecraft/client/gui/components/Button$Builder")
                        && call.name.equals("build") && call.desc.equals("()Lnet/minecraft/client/gui/components/Button;")){
                    m.instructions.set(call,new MethodInsnNode(Opcodes.INVOKESTATIC,FRAME,"button",
                            "(Lnet/minecraft/client/gui/components/Button$Builder;)Lnet/minecraft/client/gui/components/Button;",false));
                }
                if(render && insn.getOpcode()==Opcodes.RETURN){
                    InsnList post=new InsnList();
                    post.add(new VarInsnNode(Opcodes.ALOAD,0));post.add(new VarInsnNode(Opcodes.ALOAD,1));
                    post.add(new VarInsnNode(Opcodes.ILOAD,2));post.add(new VarInsnNode(Opcodes.ILOAD,3));
                    post.add(new MethodInsnNode(Opcodes.INVOKESTATIC,FRAME,"end","("+CLIENT_SCREEN+GRAPHICS+"II)V",false));
                    m.instructions.insertBefore(insn,post);
                }
                if(terminal && node.name.endsWith("/RouteComputerScreen") && m.name.equals("init")
                        && insn.getOpcode()==Opcodes.ICONST_4 && insn.getNext() instanceof VarInsnNode)
                    m.instructions.set(insn,new LdcInsnNode(Integer.MIN_VALUE));
            }
            if(!terminal)continue;
            boolean pointer=m.name.equals("mouseClicked")||m.name.equals("mouseReleased")||m.name.equals("mouseDragged")||m.name.equals("mouseScrolled");
            if(render || pointer && m.desc.startsWith("(DD")){
                InsnList pre=new InsnList();
                if(render){
                    renders++;
                    pre.add(new VarInsnNode(Opcodes.ALOAD,0));pre.add(new VarInsnNode(Opcodes.ALOAD,1));
                    pre.add(new MethodInsnNode(Opcodes.INVOKESTATIC,FRAME,"begin","("+CLIENT_SCREEN+GRAPHICS+")V",false));
                }
                for(int i=0;i<2;i++){
                    int slot=render?2+i:1+i*2;
                    pre.add(new VarInsnNode(Opcodes.ALOAD,0));
                    pre.add(new VarInsnNode(render?Opcodes.ILOAD:Opcodes.DLOAD,slot));
                    if(render)pre.add(new InsnNode(Opcodes.I2D));
                    pre.add(new InsnNode(i==0?Opcodes.ICONST_0:Opcodes.ICONST_1));
                    pre.add(new MethodInsnNode(Opcodes.INVOKESTATIC,FRAME,"pointer","("+CLIENT_SCREEN+"DI)D",false));
                    if(render)pre.add(new InsnNode(Opcodes.D2I));
                    pre.add(new VarInsnNode(render?Opcodes.ISTORE:Opcodes.DSTORE,slot));
                }
                m.instructions.insert(pre);
                m.maxStack=Math.max(m.maxStack,5);
            }
        }
        if(terminal && renders!=1)throw new IllegalStateException("Tablet render hook missing "+node.name);
    }
    private static void inheritedPointer(ClassNode node,String name,String desc){
        if(node.methods.stream().anyMatch(m->m.name.equals(name)&&m.desc.equals(desc)))return;
        MethodNode m=new MethodNode(Opcodes.ACC_PUBLIC,name,desc,null,null);
        m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));
        int i=1;
        for(Type t:Type.getArgumentTypes(desc)){
            m.instructions.add(new VarInsnNode(t.getOpcode(Opcodes.ILOAD),i));
            i+=t.getSize();
        }
        m.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,node.superName,name,desc,false));
        m.instructions.add(new InsnNode(Opcodes.IRETURN));
        m.maxLocals=m.maxStack=i;
        node.methods.add(m);
    }

    private static byte[] patch(String className, byte[] original) {
        ClassNode node = new ClassNode(Opcodes.ASM9);
        new ClassReader(original).accept(node, 0);
        Map<String, Target> classTargets = TARGETS.getOrDefault(className, Map.of());
        int replacements = 0;
        for (MethodNode method : node.methods) {
            Target target = classTargets.get(method.name + method.desc);
            if (target == null) continue;
            InsnList code = new InsnList();
            int local = (method.access & Opcodes.ACC_STATIC) == 0 ? 1 : 0;
            if ((method.access & Opcodes.ACC_STATIC) == 0) code.add(new VarInsnNode(Opcodes.ALOAD, 0));
            for (Type argument : Type.getArgumentTypes(method.desc)) {
                code.add(new VarInsnNode(argument.getOpcode(Opcodes.ILOAD), local));
                local += argument.getSize();
            }
            code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, target.helperOwner, target.helperName,
                    target.helperDescriptor, false));
            code.add(new InsnNode(target.returnOpcode));
            method.instructions = code;
            method.tryCatchBlocks.clear();
            if (method.localVariables != null) method.localVariables.clear();
            method.maxStack = Math.max(2, local);
            method.maxLocals = Math.max(method.maxLocals, local);
            replacements++;
        }
        int expected = classTargets.size();
        if(className.equals("net/newworld/core/NewWorldCore")){
            expected++;
            for(MethodNode m:node.methods)for(var n:m.instructions.toArray()){
                if(!(n instanceof org.objectweb.asm.tree.TypeInsnNode t)||n.getOpcode()!=Opcodes.NEW||
                        !t.desc.equals("net/newworld/core/ShipDisplayCapabilityRegistrar"))continue;
                var start=n.getPrevious();
                var end=n.getNext().getNext().getNext();
                if(!(start instanceof VarInsnNode v)||v.var!=1||v.getOpcode()!=Opcodes.ALOAD
                        ||n.getNext().getOpcode()!=Opcodes.DUP||n.getNext().getNext().getOpcode()!=Opcodes.INVOKESPECIAL
                        ||!(end instanceof MethodInsnNode call)||!call.name.equals("addListener"))
                    throw new IllegalStateException("Unexpected peripheral registration");
                for(var cur=start;cur!=end;){var next=cur.getNext();m.instructions.remove(cur);cur=next;}
                m.instructions.remove(end);replacements++;
            }
        }
        if(className.startsWith("net/newworld/mining/")){
            String name=className.substring(className.lastIndexOf('/')+1);
            if(MINING_SWITCH.containsKey(name)){
                replacements+=isolateMining(node);
                expected+=MINING_SWITCH.get(name);
            }
        }
        if (className.equals("net/newworld/player/PlayerShipClientEvents")) {
            for (MethodNode method : node.methods) if (method.name.equals("onClientTick")
                    && method.desc.equals("(Lnet/neoforged/neoforge/client/event/ClientTickEvent$Post;)V")) {
                method.instructions.insert(new MethodInsnNode(Opcodes.INVOKESTATIC,
                    "net/newworld/player/PlayerAlerts0720", "tick", "()V", false));
                replacements++;
            }
            expected++;
        }
        if (MINING_PHASE.equals(className)) { replacements += patchMiningYield(node); expected++; }
        if (MINING_DATA.equals(className)) { replacements += patchMiningPersistence(node); expected += 2; }
        if (MINING_STATE.equals(className)) {
            for (MethodNode m : node.methods) if (m.name.equals("resetArea") && m.desc.equals("(Ljava/lang/String;IIJ)V")) {
                InsnList hook = new InsnList(); hook.add(new VarInsnNode(Opcodes.ALOAD, 0));
                hook.add(new MethodInsnNode(Opcodes.INVOKESTATIC, MINING_YIELD, "reset", "(Ljava/lang/Object;)V", false));
                m.instructions.insert(hook); m.maxStack = Math.max(m.maxStack, 1); replacements++;
            }
            expected++;
        }
        if (TARGET_FIX_OWNER.equals(className)) { replacements += patchWaypointTarget(node); expected += 2; }
        if (ROUTE_OWNER.equals(className)) { replacements += patchWaypointRoute(node); expected += 4; }
        if ("net/newworld/navigation/Navigation0473HopAutopilot".equals(className)) {
            for (MethodNode m : node.methods) if (m.name.equals("loadFirstHop"))
                for (AbstractInsnNode insn : m.instructions.toArray()) if (insn instanceof MethodInsnNode call
                        && call.owner.equals(className) && call.name.equals("normalizeHopAltitudes")) {
                    call.owner = WAYPOINT_FIX; replacements++;
                }
            expected++;
        }
        if (TERMINAL_OWNER.equals(className)) { replacements += patchTerminalDistanceText(node); expected += 3; }
        if (RADAR_UI_OWNER.equals(className)) {
            replacements += wrapRadarFilterOverlay(node);
            expected++;
        }
        if (ROOM_PROTECTION_OWNER.equals(className)) {
            replacements += wrapConfigMethod(node, "isProtected",
                    "(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z",
                    "isProtectedConfigBase", "roomProtected", "(Ljava/lang/Object;Ljava/lang/Object;)Z", Opcodes.IRETURN);
            expected++;
        }
        if (EMERGENCY_POLICY_OWNER.equals(className)) {
            replacements += wrapConfigMethod(node, "limit", "(Ljava/lang/Object;I)I",
                    "limitConfigBase", "networkEmergencyLimit", "(Ljava/lang/Object;I)I", Opcodes.IRETURN);
            expected++;
        }
        if (REPLICATION_OWNER.equals(className)) {
            replacements += patchReplicationConstants(node);
            expected += 2;
        }
        if (NAVIGATION_UPGRADE_OWNER.equals(className)) {
            replacements += wrapConfigMethod(node, "scanBatch", "(Ljava/lang/Object;)V",
                    "scanBatchConfigBase", "navigationScanBatch", "(Ljava/lang/Object;)V", Opcodes.RETURN);
            expected++;
        }
        if (GEOLOGY_UI_OWNER.equals(className)) {
            replacements += wrapGeologyFilterOverlay(node);
            expected++;
        }
        if (TRUE_SINGLE_GEOLOGY_UI_OWNER.equals(className)) {
            replacements += wrapTrueSingleGeologyFilterOverlay(node);
            expected++;
        }
        if (GEOLOGY_ANALYSIS_UI_OWNER.equals(className)) {
            replacements += patchGeologyLockedFilterMessage(node);
            expected++;
        }
        if (GEOLOGY_TIMED_OWNER.equals(className)) {
            replacements += wrapGeologyTimedRun(node);
            expected++;
        }
        if (GEOLOGY_SCAN_OWNER.equals(className)) {
            replacements += wrapGeologyScanRecord(node);
            replacements += wrapGeologyScanSend(node);
            expected += 2;
        }
        if (GEOLOGY_CLIENT_STATE_OWNER.equals(className)) {
            replacements += wrapGeologyClientAccept(node);
            expected++;
        }
        if (PLAYER_SURVEY_BRIDGE_OWNER.equals(className)) {
            replacements += wrapPlayerSurveyBridgeHandle(node);
            expected++;
        }
        if (FE_DATA_OWNER.equals(className)) {
            replacements += wrapEnergyWithdrawals(node);
            expected++;
        }
        if (DISCOVERY_DATA_OWNER.equals(className)) {
            replacements += wrapDiscoveryRecord(node);
            expected++;
        }
        if (DISCOVERY_VALUE_OWNER.equals(className)) {
            replacements += addDiscoveryFields(node);
            expected += 2;
        }
        if (DISCOVERY_META_OWNER.equals(className)) {
            replacements += replaceLocationNormalizer(node, "normalizeKind");
            replacements += replaceLocationNormalizer(node, "normalizeSource");
            expected += 2;
            replacements += wrapDiscoveryMetaPost(node, "loadMeta",
                    "(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)V", "loadMeta0610Base", "afterLoad");
            replacements += wrapDiscoveryMetaPost(node, "saveMeta",
                    "(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)V", "saveMeta0610Base", "afterSave");
            replacements += wrapDiscoveryMetaPost(node, "saveSchema",
                    "(Ljava/lang/Object;)V", "saveSchema0610Base", "afterSaveSchema");
            expected += 3;
        }
        if (replacements != expected) {
            throw new IllegalStateException("Expected " + expected + " replacements in " + className
                    + " but applied " + replacements);
        }
        if(className.equals("net/newworld/navigation/NavigationGuiBootstrap$NavigationContainer")){
            int count=0;
            for(var method:node.methods)for(var ins:method.instructions)if(ins instanceof MethodInsnNode call &&
                    call.owner.equals(NAVIGATION_UPGRADE_OWNER)&&call.name.equals("upgradeSlotLabel")
                    &&call.desc.equals("(Ljava/lang/Object;)Ljava/lang/String;")){
                call.owner="net/newworld/player/RadarAccess";
                call.name="stats";
                count++;
            }
            if(count!=1)throw new IllegalStateException("Missing radar stats label");
        }
        if(className.equals("net/newworld/navigation/NavigationGuiBootstrap$LockedChestMenu")){
            // The legacy route CPU accepted upgrade commands in every navigation menu.
            int count=0;
            for(var method:node.methods)if(method.name.equals("clickMenuButton")){
                for(var ins:method.instructions)if(ins instanceof MethodInsnNode call &&
                        call.owner.equals(NAVIGATION_UPGRADE_OWNER)&&call.name.equals("dispatchCpuButton")
                        &&call.desc.equals("(Ljava/lang/Object;Ljava/lang/Object;I)Z")){
                    call.owner="net/newworld/player/RadarAccess";
                    count++;
                }
            }
            if(count!=1)throw new IllegalStateException("Missing radar upgrade dispatch");
        }
        String shortName=className.substring("net/newworld/".length());
        if(TABLETS.contains(shortName)||SKINS.contains(shortName))tabletSkin(node,TABLETS.contains(shortName));
        ClassWriter writer = new ClassWriter(0);
        node.accept(writer);
        return writer.toByteArray();
    }

    // Fail the build if the baseline ever changes the number of switch calls.
    private static final Map<String,Integer> MINING_SWITCH=Map.of(
        "MiningRuntime",1,"MiningPhaseRuntime",1,"MiningRoutingRuntime",1,"ReplicationFeedRuntime",1,
        "MiningGuiBootstrap$ModuleStatusContainer",3,"MiningGuiBootstrap",0,
        "MiningRuntimeBootstrap",0);
    private static String miningLabel(String s){
        return s.replace("Handbrake + Mining Shield","Handbrake + excavator switch").replace("MINING SHIELD BEKLENIYOR","KAZI KAPALI").replace("MINING SHIELD","KAZI")
                .replace("Mining Shield","Kazı").replace("miningShield","miningEnabled")
                .replace("SHIELD","KAZI").replace("TOGGLE","AÇ / KAPAT");
    }
    private static int isolateMining(ClassNode node){
        int count=0;
        String target="net/newworld/player/Auxiliary";
        for(MethodNode m:node.methods){
            if(m.name.equals("setMiningShield"))m.name="setMiningEnabled";
            for(AbstractInsnNode n:m.instructions.toArray()){
                if(n instanceof FieldInsnNode f&&f.owner.equals("net/newworld/mining/MiningStatus")
                        &&f.name.equals("WAITING_FOR_MINING_SHIELD"))f.name="OFF";
                if(n instanceof InvokeDynamicInsnNode dynamic){
                    for(int i=0;i<dynamic.bsmArgs.length;i++)
                        if(dynamic.bsmArgs[i] instanceof String s)dynamic.bsmArgs[i]=miningLabel(s);
                }
                if(n instanceof MethodInsnNode call&&call.owner.equals("net/drgmes/dwm/common/tardis/TardisStateManager")
                        &&(call.name.equals("isShieldsMiningEnabled")||call.name.equals("setShieldsMiningState"))){
                    boolean set=call.name.startsWith("set");
                    m.instructions.set(n,new MethodInsnNode(Opcodes.INVOKESTATIC,target,set?"setMining":"mining",
                        set?"(Ljava/lang/Object;Z)Z":"(Ljava/lang/Object;)Z",false));
                    count++;
                }
                if(n instanceof LdcInsnNode ldc&&ldc.cst instanceof String s){
                    if(!s.equals("isShieldsMiningEnabled")&&!s.equals("setShieldsMiningState")){
                        ldc.cst=miningLabel(s);continue;
                    }
                    ldc.cst=s.startsWith("set")?"writeMining":"readMining";
                    for(AbstractInsnNode t=n.getNext();t!=null;t=t.getNext()){
                        if(t instanceof MethodInsnNode c&&c.owner.equals(node.name)&&(c.name.equals("call")||c.name.equals("invoke"))
                                &&c.desc.equals("(Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;")){
                            c.owner=target;c.name="miningCall";count++;break;
                        }
                    }
                }
            }
        }
        return count;
    }

    private static int patchMiningYield(ClassNode node) {
        int n = 0;
        for (MethodNode m : node.methods) if (m.name.equals("extract")) {
            for (AbstractInsnNode insn : m.instructions.toArray()) if (insn instanceof FieldInsnNode f
                    && f.getOpcode() == Opcodes.PUTFIELD && f.owner.equals(MINING_STATE) && f.name.equals("minedTargets") && f.desc.equals("J")) {
                InsnList hook = new InsnList(); hook.add(new VarInsnNode(Opcodes.ALOAD, 8)); hook.add(new VarInsnNode(Opcodes.ALOAD, 11));
                hook.add(new MethodInsnNode(Opcodes.INVOKESTATIC, MINING_YIELD, "record", "(Ljava/lang/Object;Ljava/lang/Object;)V", false));
                hook.add(new VarInsnNode(Opcodes.ALOAD, 1)); // exterior level
                hook.add(new VarInsnNode(Opcodes.ALOAD, 12)); // successful target
                hook.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "net/newworld/player/DepositRuntime", "mined", "(Ljava/lang/Object;Ljava/lang/Object;)V", false));
                m.instructions.insert(insn, hook); m.maxStack = Math.max(m.maxStack, 2); n++;
            }
        }
        return n;
    }
    private static int patchMiningPersistence(ClassNode node) {
        int n = 0;
        for (MethodNode m : node.methods) if (m.name.equals("save") || m.name.equals("load")) {
            boolean save = m.name.equals("save");
            for (AbstractInsnNode insn : m.instructions.toArray()) if (insn.getOpcode() == Opcodes.ARETURN) {
                InsnList hook = new InsnList(); hook.add(new InsnNode(Opcodes.DUP)); hook.add(new VarInsnNode(Opcodes.ALOAD, 0));
                if (save) hook.add(new InsnNode(Opcodes.SWAP));
                hook.add(new MethodInsnNode(Opcodes.INVOKESTATIC, MINING_YIELD, save ? "write" : "read", "(Ljava/lang/Object;Ljava/lang/Object;)V", false));
                m.instructions.insertBefore(insn, hook); m.maxStack += 2; n++;
            }
        }
        return n;
    }
    private static int patchWaypointTarget(ClassNode node) {
        int changed = 0;
        for (MethodNode m : node.methods) if (m.name.equals("preciseTargetItem")) {
            for (AbstractInsnNode insn : m.instructions.toArray()) if (insn instanceof MethodInsnNode call) {
                if (call.owner.equals(TARGET_FIX_OWNER) && call.name.equals("resolveLandingY")) {
                    m.instructions.insertBefore(call, new VarInsnNode(Opcodes.ALOAD, 4));
                    call.owner = WAYPOINT_FIX; call.name = "displayY";
                    call.desc = "(Ljava/lang/Object;Ljava/lang/String;IIILjava/lang/Object;)I"; changed++;
                } else if (call.name.equals("intField") && call.getPrevious().getPrevious() instanceof LdcInsnNode key
                        && "distance".equals(key.cst)) {
                    m.instructions.insertBefore(call, new VarInsnNode(Opcodes.ALOAD, 1));
                    call.owner = WAYPOINT_FIX; call.name = "terminalDistance";
                    call.desc = "(Ljava/lang/Object;Ljava/lang/String;ILjava/lang/Object;)I"; changed++;
                }
            }
            m.maxStack += 1;
        }
        return changed;
    }

    private static int patchWaypointRoute(ClassNode node) {
        int changed = 0;
        for (MethodNode m : node.methods) if (m.name.equals("calculate") && m.desc.equals("(Ljava/lang/Object;Ljava/lang/Object;)Z")) {
            for (AbstractInsnNode insn : m.instructions.toArray()) {
                if (insn instanceof MethodInsnNode call && call.owner.equals(ROUTE_OWNER) && call.name.equals("surfaceY")) {
                    m.instructions.insertBefore(call, new VarInsnNode(Opcodes.ALOAD, 6));
                    call.owner = WAYPOINT_FIX; call.name = "routeY";
                    call.desc = "(Ljava/lang/Object;IIILjava/lang/Object;)I"; changed++;
                } else if (insn instanceof MethodInsnNode call && call.owner.equals("net/newworld/navigation/Navigation0473HopAutopilot") && call.name.equals("loadFirstHop")) {
                    m.instructions.insertBefore(call, new VarInsnNode(Opcodes.ALOAD, 6));
                    call.owner = WAYPOINT_FIX;
                    call.desc = "(Ljava/lang/Object;L" + ROUTE_OWNER + "$Plan;Ljava/lang/Object;)V"; changed++;
                } else if (insn instanceof org.objectweb.asm.tree.TypeInsnNode type && type.getOpcode() == Opcodes.NEW
                        && type.desc.equals(ROUTE_OWNER + "$Plan")) {
                    InsnList code = new InsnList();
                    code.add(new VarInsnNode(Opcodes.ILOAD, 26)); code.add(new VarInsnNode(Opcodes.ALOAD, 6));
                    code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, WAYPOINT_FIX, "hopCount", "(ILjava/lang/Object;)I", false));
                    code.add(new VarInsnNode(Opcodes.ISTORE, 26)); m.instructions.insertBefore(insn, code); changed++;
                }
            }
            m.maxStack += 1;
        }
        return changed;
    }

    private static int patchTerminalDistanceText(ClassNode node) {
        int changed = 0;
        for (MethodNode m : node.methods) if (m.name.equals("renderTargetPanel") || m.name.equals("renderRoute")) {
            for (AbstractInsnNode insn : m.instructions.toArray()) if (insn instanceof InvokeDynamicInsnNode indy
                    && indy.desc.equals("(Ljava/lang/String;)Ljava/lang/String;") && indy.bsmArgs.length > 0
                    && "\u0001 BLOCKS".equals(indy.bsmArgs[0])) {
                m.instructions.set(indy, new MethodInsnNode(Opcodes.INVOKESTATIC, WAYPOINT_FIX,
                        "distanceText", "(Ljava/lang/String;)Ljava/lang/String;", false)); changed++;
            }
        }
        return changed;
    }

    private static int wrapRadarFilterOverlay(ClassNode node) {
        MethodNode original = null;
        for (MethodNode method : node.methods) {
            if (RADAR_OVERLAY_NAME.equals(method.name) && RADAR_OVERLAY_DESC.equals(method.desc)) {
                original = method;
                break;
            }
        }
        if (original == null) return 0;

        original.name = RADAR_OVERLAY_BASE_NAME;
        String[] exceptions = original.exceptions == null ? null : original.exceptions.toArray(new String[0]);
        MethodNode wrapper = new MethodNode(original.access, RADAR_OVERLAY_NAME, RADAR_OVERLAY_DESC,
                original.signature, exceptions);
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 1));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ILOAD, 2));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ILOAD, 3));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 4));
        wrapper.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                "net/newworld/navigation/Navigation0592RadarFilterOverlayFix", "render",
                "(Ljava/lang/Object;Ljava/lang/Object;IILjava/lang/Object;)V", false));
        wrapper.instructions.add(new InsnNode(Opcodes.RETURN));
        wrapper.maxStack = 5;
        wrapper.maxLocals = 5;
        node.methods.add(wrapper);
        return 1;
    }

    private static int wrapGeologyFilterOverlay(ClassNode node) {
        String descriptor = "(Ljava/lang/Object;Ljava/lang/Object;)V";
        MethodNode original = null;
        for (MethodNode method : node.methods) {
            if ("drawExistingPopup".equals(method.name) && descriptor.equals(method.desc)) {
                original = method;
                break;
            }
        }
        if (original == null) return 0;

        original.name = "drawExistingPopup0601Base";
        String[] exceptions = original.exceptions == null ? null : original.exceptions.toArray(new String[0]);
        MethodNode wrapper = new MethodNode(original.access, "drawExistingPopup", descriptor,
                original.signature, exceptions);
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 1));
        wrapper.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                "net/newworld/navigation/Navigation0601GeologyFilterOverlayFix", "render", descriptor, false));
        wrapper.instructions.add(new InsnNode(Opcodes.RETURN));
        wrapper.maxStack = 2;
        wrapper.maxLocals = 2;
        node.methods.add(wrapper);
        return 1;
    }

    private static int wrapTrueSingleGeologyFilterOverlay(ClassNode node) {
        String descriptor = "(Ljava/lang/Object;Ljava/lang/Object;)V";
        MethodNode original = find(node, "drawFilterPopup", descriptor);
        if (original == null) return 0;
        original.name = "drawFilterPopup0632Base";
        MethodNode wrapper = wrapper(original, "drawFilterPopup");
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 1));
        wrapper.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                "net/newworld/navigation/Navigation0601GeologyFilterOverlayFix", "renderTrueSingle",
                descriptor, false));
        wrapper.instructions.add(new InsnNode(Opcodes.RETURN));
        wrapper.maxStack = 2;
        wrapper.maxLocals = 2;
        node.methods.add(wrapper);
        return 1;
    }

    private static int wrapGeologyTimedRun(ClassNode node) {
        String descriptor = "(Lnet/newworld/navigation/Navigation0540GeologyTimedScan$Job;)V";
        MethodNode original = null;
        for (MethodNode method : node.methods) {
            if ("runImmediate".equals(method.name) && descriptor.equals(method.desc)) {
                original = method;
                break;
            }
        }
        if (original == null) return 0;

        original.name = "runImmediate0630Base";
        String[] exceptions = original.exceptions == null ? null : original.exceptions.toArray(new String[0]);
        MethodNode wrapper = new MethodNode(original.access, "runImmediate", descriptor,
                original.signature, exceptions);
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        wrapper.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                "net/newworld/navigation/Navigation0630GeologyAnalysis", "runImmediate",
                "(Ljava/lang/Object;)V", false));
        wrapper.instructions.add(new InsnNode(Opcodes.RETURN));
        wrapper.maxStack = 1;
        wrapper.maxLocals = 1;
        node.methods.add(wrapper);
        return 1;
    }

    private static int patchGeologyLockedFilterMessage(ClassNode node) {
        int replacements = 0;
        for (MethodNode method : node.methods) {
            for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null; ) {
                AbstractInsnNode next = instruction.getNext();
                if (instruction instanceof LdcInsnNode constant
                        && "NO DEPOSIT FAMILIES IN CURRENT SCAN".equals(constant.cst)) {
                    method.instructions.set(instruction, new MethodInsnNode(Opcodes.INVOKESTATIC,
                            "net/newworld/navigation/Navigation0630GeologyAnalysis", "lockedFilterMessage",
                            "()Ljava/lang/String;", false));
                    replacements++;
                }
                instruction = next;
            }
        }
        return replacements;
    }

    private static int wrapGeologyScanRecord(ClassNode node) {
        String descriptor = "(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Lnet/newworld/navigation/Navigation0520GeologyScanRuntime$Hit;)V";
        MethodNode original = find(node, "record", descriptor);
        if (original == null) return 0;
        original.name = "record0631Base";
        MethodNode wrapper = wrapper(original, "record");
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 1));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 2));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 3));
        wrapper.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                "net/newworld/navigation/Navigation0630GeologyAnalysis", "captureScanRecord",
                "(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)V", false));
        wrapper.instructions.add(new InsnNode(Opcodes.RETURN));
        wrapper.maxStack = 4;
        wrapper.maxLocals = 4;
        node.methods.add(wrapper);
        return 1;
    }

    private static int wrapGeologyScanSend(ClassNode node) {
        String descriptor = "(Ljava/lang/Object;I)V";
        MethodNode original = find(node, "send", descriptor);
        if (original == null) return 0;
        original.name = "send0631Base";
        MethodNode wrapper = wrapper(original, "send");
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ILOAD, 1));
        wrapper.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                "net/newworld/navigation/Navigation0630GeologyAnalysis", "sendScanPacket",
                descriptor, false));
        wrapper.instructions.add(new InsnNode(Opcodes.RETURN));
        wrapper.maxStack = 2;
        wrapper.maxLocals = 2;
        node.methods.add(wrapper);
        return 1;
    }

    private static int wrapGeologyClientAccept(ClassNode node) {
        String descriptor = "(I)V";
        MethodNode original = find(node, "acceptLegacy", descriptor);
        if (original == null) return 0;
        original.name = "acceptLegacy0631Base";
        MethodNode wrapper = wrapper(original, "acceptLegacy");
        wrapper.instructions.add(new VarInsnNode(Opcodes.ILOAD, 0));
        wrapper.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                "net/newworld/navigation/Navigation0630GeologyAnalysis", "acceptLegacy",
                descriptor, false));
        wrapper.instructions.add(new InsnNode(Opcodes.RETURN));
        wrapper.maxStack = 1;
        wrapper.maxLocals = 1;
        node.methods.add(wrapper);
        return 1;
    }

    private static MethodNode find(ClassNode node, String name, String descriptor) {
        for (MethodNode method : node.methods) {
            if (name.equals(method.name) && descriptor.equals(method.desc)) return method;
        }
        return null;
    }

    private static MethodNode wrapper(MethodNode original, String name) {
        String[] exceptions = original.exceptions == null ? null : original.exceptions.toArray(new String[0]);
        return new MethodNode(original.access, name, original.desc, original.signature, exceptions);
    }

    private static int wrapConfigMethod(ClassNode node, String methodName, String descriptor, String baseName,
                                        String helperName, String helperDescriptor, int returnOpcode) {
        MethodNode original = null;
        for (MethodNode method : node.methods) {
            if (methodName.equals(method.name) && descriptor.equals(method.desc)) { original = method; break; }
        }
        if (original == null) return 0;
        original.name = baseName;
        String[] exceptions = original.exceptions == null ? null : original.exceptions.toArray(new String[0]);
        MethodNode wrapper = new MethodNode(original.access, methodName, descriptor, original.signature, exceptions);
        int local = 0;
        for (Type argument : Type.getArgumentTypes(descriptor)) {
            wrapper.instructions.add(new VarInsnNode(argument.getOpcode(Opcodes.ILOAD), local));
            local += argument.getSize();
        }
        wrapper.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                "net/newworld/config/NewWorldTuning", helperName, helperDescriptor, false));
        wrapper.instructions.add(new InsnNode(returnOpcode));
        wrapper.maxStack = Math.max(2, local);
        wrapper.maxLocals = local;
        node.methods.add(wrapper);
        return 1;
    }

    private static int patchReplicationConstants(ClassNode node) {
        MethodNode process = null;
        for (MethodNode method : node.methods) {
            if ("process".equals(method.name) && "(Ljava/lang/Object;Ljava/lang/Object;)V".equals(method.desc)) {
                process = method;
                break;
            }
        }
        if (process == null) return 0;
        int replacements = 0;
        for (AbstractInsnNode instruction = process.instructions.getFirst(); instruction != null; ) {
            AbstractInsnNode next = instruction.getNext();
            if (instruction instanceof LdcInsnNode constant && constant.cst instanceof Long value) {
                String helper = value == 5L ? "replicationIntervalTicks" : (value == 64L ? "replicationBatchSize" : null);
                if (helper != null) {
                    process.instructions.set(instruction, new MethodInsnNode(Opcodes.INVOKESTATIC,
                            "net/newworld/config/NewWorldTuning", helper, "()J", false));
                    replacements++;
                }
            }
            instruction = next;
        }
        return replacements;
    }

    private static int wrapEnergyWithdrawals(ClassNode node) {
        String descriptor = "(Ljava/lang/String;JJZ)J";
        MethodNode original = null;
        for (MethodNode method : node.methods) if (method.name.equals("remove") && method.desc.equals(descriptor)) original = method;
        if (original == null) return 0;
        original.name = "remove0670Base";
        MethodNode wrapper = new MethodNode(original.access, "remove", descriptor, original.signature, null);
        // Preserve original synchronized withdrawal and simulation semantics; observe its actual return only.
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 1));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 1));
        wrapper.instructions.add(new VarInsnNode(Opcodes.LLOAD, 2));
        wrapper.instructions.add(new VarInsnNode(Opcodes.LLOAD, 4));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ILOAD, 6));
        wrapper.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, FE_DATA_OWNER, original.name, descriptor, false));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ILOAD, 6));
        wrapper.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                "net/newworld/player/OverviewEnergyMeter0670", "record", "(Ljava/lang/Object;Ljava/lang/String;JZ)J", false));
        wrapper.instructions.add(new InsnNode(Opcodes.LRETURN));
        wrapper.maxStack = 9; wrapper.maxLocals = 7;
        node.methods.add(wrapper);
        return 1;
    }

    private static int wrapPlayerSurveyBridgeHandle(ClassNode node) {
        String descriptor = "(Ljava/lang/Object;Ljava/lang/Object;)V";
        MethodNode original = null;
        for (MethodNode method : node.methods) {
            if ("handle".equals(method.name) && descriptor.equals(method.desc)) {
                original = method;
                break;
            }
        }
        if (original == null) return 0;

        original.name = "handle0650Base";
        String[] exceptions = original.exceptions == null ? null : original.exceptions.toArray(new String[0]);
        MethodNode wrapper = new MethodNode(original.access, "handle", descriptor,
                original.signature, exceptions);
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 1));
        wrapper.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                "net/newworld/player/PlayerDiscoveries0650", "handlePayload",
                descriptor, false));
        wrapper.instructions.add(new InsnNode(Opcodes.RETURN));
        wrapper.maxStack = 2;
        wrapper.maxLocals = 2;
        node.methods.add(wrapper);
        return 1;
    }

    private static int wrapDiscoveryRecord(ClassNode node) {
        String descriptor = "(Ljava/lang/String;Lnet/newworld/navigation/NavigationDiscoverySavedData$Discovery;)V";
        MethodNode original = null;
        for (MethodNode method : node.methods) {
            if ("record".equals(method.name) && descriptor.equals(method.desc)) { original = method; break; }
        }
        if (original == null) return 0;

        original.name = "record0610Base";
        String[] exceptions = original.exceptions == null ? null : original.exceptions.toArray(new String[0]);
        MethodNode wrapper = new MethodNode(original.access, "record", descriptor, original.signature, exceptions);
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 1));
        wrapper.instructions.add(new VarInsnNode(Opcodes.ALOAD, 2));
        wrapper.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                "net/newworld/navigation/Navigation0610DiscoveryRuntime", "record",
                "(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)V", false));
        wrapper.instructions.add(new InsnNode(Opcodes.RETURN));
        wrapper.maxStack = 3;
        wrapper.maxLocals = 3;
        node.methods.add(wrapper);
        return 1;
    }

    private static int addDiscoveryFields(ClassNode node) {
        int added = 0;
        if (node.fields.stream().noneMatch(field -> "analysisLevel".equals(field.name))) {
            node.fields.add(new FieldNode(Opcodes.ACC_PUBLIC, "analysisLevel", "I", null, null));
            added++;
        }
        if (node.fields.stream().noneMatch(field -> "lastSeenAt".equals(field.name))) {
            node.fields.add(new FieldNode(Opcodes.ACC_PUBLIC, "lastSeenAt", "J", null, null));
            added++;
        }
        return added;
    }

    private static int replaceLocationNormalizer(ClassNode node, String name) {
        for (MethodNode method : node.methods) {
            if (!method.name.equals(name) || !method.desc.equals("(Ljava/lang/String;)Ljava/lang/String;")) continue;
            method.instructions.clear(); method.tryCatchBlocks.clear();
            if (method.localVariables != null) method.localVariables.clear();
            method.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
            method.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "net/newworld/player/PlayerLocation0692", name, method.desc, false));
            method.instructions.add(new InsnNode(Opcodes.ARETURN)); method.maxStack = 1; method.maxLocals = 1;
            return 1;
        }
        return 0;
    }

    private static int wrapDiscoveryMetaPost(ClassNode node, String methodName, String descriptor,
                                              String baseName, String helperName) {
        MethodNode original = null;
        for (MethodNode method : node.methods) {
            if (methodName.equals(method.name) && descriptor.equals(method.desc)) { original = method; break; }
        }
        if (original == null) return 0;

        original.name = baseName;
        String[] exceptions = original.exceptions == null ? null : original.exceptions.toArray(new String[0]);
        MethodNode wrapper = new MethodNode(original.access, methodName, descriptor, original.signature, exceptions);
        int local = 0;
        for (Type argument : Type.getArgumentTypes(descriptor)) {
            wrapper.instructions.add(new VarInsnNode(argument.getOpcode(Opcodes.ILOAD), local));
            local += argument.getSize();
        }
        wrapper.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC, DISCOVERY_META_OWNER,
                baseName, descriptor, false));
        local = 0;
        for (Type argument : Type.getArgumentTypes(descriptor)) {
            wrapper.instructions.add(new VarInsnNode(argument.getOpcode(Opcodes.ILOAD), local));
            local += argument.getSize();
        }
        wrapper.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                "net/newworld/navigation/Navigation0610DiscoveryRuntime", helperName, descriptor, false));
        wrapper.instructions.add(new InsnNode(Opcodes.RETURN));
        wrapper.maxStack = Math.max(3, local);
        wrapper.maxLocals = local;
        node.methods.add(wrapper);
        return 1;
    }

    private static void add(String owner, String methodKey, String helperOwner, String helperName,
                            String helperDescriptor, int returnOpcode) {
        TARGETS.computeIfAbsent(owner, unused -> new HashMap<>())
                .put(methodKey, new Target(helperOwner, helperName, helperDescriptor, returnOpcode));
    }
}
