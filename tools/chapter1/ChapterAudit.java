import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;

/** Run on the server thread in an isolated development world after datapacks load. */
public final class ChapterAudit {
    private ChapterAudit() {}

    public static int export(MinecraftServer server, Path dir) throws IOException {
        Files.createDirectories(dir);
        Files.write(dir.resolve("items.txt"), BuiltInRegistries.ITEM.keySet().stream()
                .map(Object::toString).sorted().toList());
        var manager = server.getRecipeManager();
        int checked = 0;
        try (var out = Files.newBufferedWriter(dir.resolve("recipes.txt"))) {
            for (var holder : manager.getRecipes()) {
                var recipe = holder.value();
                boolean own = holder.id().getNamespace().equals("newworldcore");
                ItemStack result;
                try {
                    result = recipe.getResultItem(server.registryAccess());
                } catch (RuntimeException incompatible) {
                    if (own) throw incompatible;
                    System.err.println("Skipped dynamic result " + holder.id());
                    continue;
                }
                if (result.isEmpty()) continue;
                var id = BuiltInRegistries.ITEM.getKey(result.getItem());
                out.write(id + " " + holder.id() + " " + recipe.getType());
                if (own || recipe.getType() == RecipeType.CRAFTING) {
                    for (var slot : recipe.getIngredients()) {
                        ItemStack[] options = slot.getItems();
                        out.write(" " + (options.length == 0 ? "_" :
                                BuiltInRegistries.ITEM.getKey(options[0].getItem())));
                    }
                }
                out.newLine();
                if (own && recipe instanceof ShapedRecipe shape) {
                    List<ItemStack> slots = shape.getIngredients().stream().map(i ->
                            i.getItems().length == 0 ? ItemStack.EMPTY : i.getItems()[0].copy()).toList();
                    var input = CraftingInput.of(shape.getWidth(), shape.getHeight(), slots);
                    var match = manager.getRecipeFor(RecipeType.CRAFTING, input, server.overworld());
                    if (match.isEmpty() || !match.get().id().equals(holder.id()))
                        throw new IllegalStateException("Conflicting recipe " + holder.id());
                    checked++;
                }
            }
        }
        // A successful load count cannot establish which optional integrations survived.
        try (var out = Files.newBufferedWriter(dir.resolve("recipe-types.tsv"))) {
            for (var holder : manager.getRecipes()) {
                var recipe = holder.value();
                var type = BuiltInRegistries.RECIPE_SERIALIZER.getKey(recipe.getSerializer());
                out.write(holder.id() + "\t" + type);
                out.newLine();
            }
        }
        try (var out = Files.newBufferedWriter(dir.resolve("item-tags.tsv"))) {
            for (var tag : BuiltInRegistries.ITEM.getTags().toList()) {
                out.write(tag.getFirst().location() + "\t" + tag.getSecond().size());
                out.newLine();
            }
        }
        return checked;
    }
}
