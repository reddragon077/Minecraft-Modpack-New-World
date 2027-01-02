<div align="center">

# New World

[**Türkçe**](README.md) · **English**

**Minecraft Java 1.21.1** · NeoForge 21.1.268 · Java 21 · Single-player alpha 0.5.116.0

[Order 64 sandwiches from the ME terminal](docs/Gemi_Mutfagi.md#ae2-ile-64-sandviç) · Set a processing pattern for one bread, one cooked salmon and one carrot. Connect a Pattern Provider and an Import Bus to the hob. Sneak and right-click with an empty main hand to configure its six faces.

[Galley and hydroponics (Turkish guide)](docs/Gemi_Mutfagi.md) · Use your ship's range for Farmer's Delight and Corn Delight recipes. Check a meal's effect before cooking. Choose from 13 crops across four active trays per ship.

[Nano visor and provisions (Turkish guide)](docs/Nano_Vizor.md) · Press **F8** to drink. Open **N → Voyage → Nutrition / Canteen → Diet effects** for bonuses, penalties and meal suggestions. Bring all five groups to 60 or 80 to improve movement, mining, attack speed and healing while saving 10% or 20% water.

[Planet conditions and six modules (Turkish guide)](docs/Gezegen_Kosullari.md) · Open **N → Voyage → Climate** to check gravity, gas and radiation. Research a carbon filter with a block of coal before landing on Köz.

[Bridge helm](docs/Gemi_Donanimi.md#köprü-konsolu) · Right-click any F1 sloping console to fly, set coordinates, operate shields and access the ship systems. Leave the original TARDIS console loaded inside the ship. Sneak and right-click with an empty main hand to change the desk shape.

[Tanık instruments](docs/Gemi_Donanimi.md#tanık-panelleri) · Install navigation upgrades at the radar. Check the flight plan and individual jumps on the route computer.

[Live bridge displays](docs/Gemi_Donanimi.md#köprü-ekranları) · Right-click a screen to open the ship tablet. Try the `nw_bridge_demo` layout in a creative copy. Back up your world before updating. Stock screens convert in place. Other ComputerCraft and Advanced Peripherals blocks and items can disappear.

[Connected surfaces and 54 ship fittings](docs/Kopru_Dekor.md) · [29 WorldEdit layouts (Turkish)](structures/nw_kit/README.md) · [Room travel](structures/nw_deck/README.md) · [Equipment gallery](docs/Gemi_Donanimi.md)

Take the bridge lift down two floors on a new ship. The [matrix tablet](docs/Gemi_Donanimi.md#tablet) shows live stats and a separate upgrades tab for permanent parts. The fuel-free arc reactor supplies the ship and connected machines, up to 100,000 FE/t. Engage the handbrake and start excavation from either mining panel. Releasing the brake stops excavation. Shields operate independently. Existing ships keep their layout.

[Ship tour](#your-first-ten-minutes) · [First jump](#the-first-jump) · [Installation](#installation) · [Feedback](#feedback)

</div>

![The bridge of your ship, with a central console and workstations along both sides](docs/gorseller/essence/kopru.png)

> A voice tries to call you by name. The screen draws a blank.

**You wake up on a ship with no memory, a suit of Quantum armor you can’t take off, and fifteen minutes of life support outside.**

New World is a sci-fi survival and automation modpack where your base travels with you. On your first trip out, a few logs are worth bringing home. Later, you can fly the ship to a deposit you surveyed, mine it from the bridge, and cast the metal on the deck below. When you finally leave the Overworld, the workshop you built comes with you.

There’s one catch. **You can’t add rooms until you land on Köz.** Your first foundry has to share the reactor room with your early machines. How much of that space would you give up for automation?

*The quest book and custom ship screens are in Turkish. This guide pairs the labels you’ll see with English instructions. The screenshots come from test worlds with some quests and destinations unlocked for the tour.*

## Your first ten minutes

Open **FTB Quests** from your inventory and select **Gemi Tanıtımı** (Ship Tour). Press **N → Sefer** (Expedition) to see your next stop.

[![Ship Tour quest chain with two completed stops and the Quantum helmet up next](docs/gorseller/essence/gemi-turu.png)](docs/gorseller/essence/gemi-turu.png)

Try storing an item in the **AE2** terminal and taking it back out. Across the bridge, inspect the **Replication** terminal. The storage network and these terminals are already aboard. The replicator itself comes later, and replication is limited to raw resources.

After the helmet tutorial, [prepare a backup body on the clone deck](docs/21_Tanik_Sefer.md#klon-ve-kurtarma). If you die, open **N → Sefer → Kurtarma** to check your last coordinates and review the cost of flying back to collect your gear.

After **İkinci deri** (Second Skin), visit the [galley, infirmary and decontamination station](docs/Gemi_Mutfagi.md) on the middle deck. New ships have all three. Make your first sandwich before leaving. The tour continues with the radar and mining terminals and the power, engine and warp matrices downstairs. Return to the entrance to unlock the outer door. There are **261 quests across 37 chapters**, including 113 optional quests. Before your first jump, check your protection and return supplies under **N → Voyage → Preflight**.

On your first survey, the tablet picks up an eleven-second transmission from [Station 11](docs/21_Tanik_Sefer.md#istasyon-11). Follow the signal and put the recordings in order to recover the power circuit schematic. Find the pump house and the silent relay, then compare their clocks in the ship archive. Why did the water start flowing before impact? Take a final gas reading at Well Eleven to chart a course for Köz. Before flight, check the engine drive in the [matrix maintenance panel](docs/Gemi_Donanimi.md#matris-bakımı).

### Reading a quest

In **Ellerim biliyor** (“My hands remember”), the task is to make a crafting table. Click its icon under **Görevler** (Tasks) to open the recipe in JEI. Some recipes appear only after the relevant research or landing. Press **R** over a product or **U** over a station or ingredient. The [ship station pages](docs/Gemi_Mutfagi.md#jei) list inputs, energy, time and prerequisites in Turkish.

| 1 · Select the item under Tasks | 2 · Check the recipe in JEI |
|:---:|:---:|
| [![Crafting table task on the left and bread reward on the right](docs/gorseller/essence/ellerim-biliyor.png)](docs/gorseller/essence/ellerim-biliyor.png) | [![JEI shows four planks arranged in a square](docs/gorseller/essence/tarif.png)](docs/gorseller/essence/tarif.png) |

## Your first fifteen minutes outside

Right-click the air with the **Tanık** tablet to open the ship’s tools. Use **Tarama** (Survey) near a structure or ore deposit to save a field record. You can already move the ship between locations on the same planet before you craft a jump chip.

| Tanık · Ship tools | Sefer · Life support and travel |
|:---:|:---:|
| [![Tablet home screen with eight tools and three station shortcuts](docs/gorseller/essence/tanik.png)](docs/gorseller/essence/tanik.png) | [![Expedition screen showing the time available outside](docs/gorseller/essence/sefer.png)](docs/gorseller/essence/sefer.png) |

When the timer runs out, the ship recalls you. **One minute aboard restores a full charge** at every tier. Hızlı dolum (Fast recharge) cuts that to 30 seconds. Use that time to unload, check the radar, or start a research project.

<details>
<summary><strong>F6 · How to stay outside longer</strong></summary>

There are 42 skills across six trees. In the Expedition tree, **Nabız** (Pulse), **Çift filtre** (Dual filter) and **Kapalı devre** (Closed circuit) raise capacity to 20, 25 and 30 minutes. Heat, gas, radiation and dehydration can shorten an expedition. The other trees cover movement, mining, exploration, health, and engineering.

| Crew log · How to earn points | Skills · Where to spend them |
|:---:|:---:|
| [![The crew log lists progress toward skill points](docs/gorseller/essence/beceri-gunlugu.png)](docs/gorseller/essence/beceri-gunlugu.png) | [![The Expedition skill tree branches out from Pulse](docs/gorseller/essence/beceriler.png)](docs/gorseller/essence/beceriler.png) |

</details>

## Your first ingot

Take the research and navigation consoles, Multi Builder Tool, and ingot mold from the maintenance barrel near **X −4, Y 124, Z −21**. Fuel the existing Powah starter reactor and begin **Güç** (Power) research with charcoal.

Bring back raw metal matching a deposit you surveyed. **Metalürji** (Metallurgy) takes three minutes and costs 50,000 FE before skill discounts. You can head back outside while it runs. If power fails, research pauses and keeps your progress.

[![The research console shows the selected study, input slots, and the ship’s energy reserve](docs/gorseller/essence/laboratuvar.png)](docs/gorseller/essence/laboratuvar.png)

Ordinary furnaces and blast furnaces won’t turn ore into ingots. Craft the seven parts shown in **Yedi parça** (Seven Parts), then select **Productive Metalworks → Gemi Dökümhanesi** (Ship Foundry) in the Multi Builder Tool. The plan uses the parts in your inventory.

| The seven parts and their recipe links | The assembled foundry in the reactor room |
|:---:|:---:|
| [![The Seven Parts quest shows the components needed for the build](docs/gorseller/essence/yedi-parca.png)](docs/gorseller/essence/yedi-parca.png) | [![The compact foundry with its tap directly above the casting table](docs/gorseller/essence/dokumhane.png)](docs/gorseller/essence/dokumhane.png) |

**The starter foundry runs on lava.** Fill the tank, place the mold on the casting table, and load raw iron through the Black Foundry Controller. Open the tap. Once the ingot cools, right-click the table with an empty hand to complete **İlk külçe** (First Ingot). The mold stays in place.

### Make room for a workshop

Your research console works on its own. After **Güç** (Power), you can build a [sample scanner and a refit bench](structures/nw_lab/README.md) in your ship. Each unit takes a 3 × 2 footprint and stands two blocks high. The scanner runs research and prints boards. The bench upgrades expedition tools without losing their names or enchantments. The five CelesTech quests are optional.

## The first jump

Your damaged navigation card holds a clue to **Köz** (“Ember”). To turn it into a route, you’ll need energized steel from Powah, logic processors from AE2, and research from your lab. Install the planetary drive in the engine matrix, finish the coordinate calculation, then craft the jump chip.

Insert the chip into **Seyir arşivi** (Navigation Archive) and press **Kaydet** (Save). The route stays unlocked. Each flight still costs energy.

- The ship can produce the first 300 units of warp energy (WE) using FE alone. Each Ender Pearl lets it generate another 100 WE up to 1,000 WE.
- With **1,000 WE** ready, release the handbrake and choose **N → Sefer → Köz**. Bring reactor fuel and Ender Pearls for the return trip.

| The first route is ready | Your ship’s door on Köz |
|:---:|:---:|
| [![Köz is available while later destinations still need chips](docs/gorseller/essence/rotalar.png)](docs/gorseller/essence/rotalar.png) | [![The ship’s exterior stands among the red cliffs of Köz](docs/gorseller/essence/koz.png)](docs/gorseller/essence/koz.png) |

On Köz, stand under open sky at least 96 blocks from the ship, hold red sand, and select **Numune al** (Take Sample). For the next chip, combine the sample with two **Immersive Engineering** steel plates, compressed iron, and a **PneumaticCraft** printed circuit board. You can now expand your ship or build an optional surface Void Miner. Its essences feed the Replication network through the Disintegrator.

<details>
<summary><strong>Later destinations</strong> · Progression spoilers</summary>

| Destination | What changes |
|---|---|
| Kırağı | Combine Oritech machine cores with Ender IO alloys. |
| Arşiv | Magic opens up. The next chip needs Manasteel and Prudentium. |
| Yarık | Use Mekanism to make atomic alloys and a polonium pellet. |
| Yankı | Install a universal drive and charge 2,500 WE to reach another universe. |

</details>

## Installation

Start with a separate CurseForge profile and a fresh **single-player Survival** world. Back up older worlds before trying this alpha, particularly if they used Create or ProjectE. Multiplayer progression and long sessions still need testing.

**If you have a CurseForge pack ZIP**, import it directly through **Minecraft → Import**. A pack ZIP has `manifest.json` and `overrides/` at its root. Leave the optional Reliable EMI integration disabled. JEI is the main recipe viewer.

**If you’re starting from GitHub**, [download the source ZIP](https://github.com/reddragon077/Minecraft-Modpack-New-World/archive/refs/heads/main.zip) and extract it. On Windows, open PowerShell 7 in the folder containing `manifest.json` and `tools`, then run the [packaging script](tools/build-curseforge-package.ps1).

```powershell
pwsh -NoProfile -File .\tools\build-curseforge-package.ps1
```

Both project builds and all 27 public schematics are included. Import the resulting **`dist\New-World-development.zip`** into CurseForge without extracting it. Check the profile for Minecraft **1.21.1** and NeoForge **21.1.268**. Set the game language to **Türkçe** to match the screenshots.

## Feedback

Where did you first have to stop and ask what to do next? If you design modpacks, we’d especially like to hear **what you’d ask players to automate before their first jump**.

[Share feedback on GitHub](https://github.com/reddragon077/Minecraft-Modpack-New-World/issues/new) · [Mod list](mods/00_kullan%C4%B1lan%20modlar%20.md) · [Version pins](pack-lock.json)

More in Turkish · [Gallery](docs/Galeri.md) · [Research](docs/20_Chapter_1_Kurtarma.md) · [Foundry layout](docs/08_Production_Chamber.md) · [Known issues](docs/Known%20Issues.md) · [Changelog](CHANGELOG.md)
