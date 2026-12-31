import java.util.HashSet;
import java.util.List;
import java.util.Map;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.world.item.ItemStack;

/** Test client only. Call verify on the render thread after JEI finishes loading a full pack. */
public final class StationJeiAudit {
    private StationJeiAudit(){}
    private static final Map<String,Integer> EXPECTED=Map.of(
        "galley",143,"water",2,"hydroponics",13,"research",16,"refit",12,
        "archive",7,"warp_feed",6,"treatment",1,"rinse",1);

    public static int verify(IJeiRuntime jei){
        var manager=jei.getRecipeManager();
        var groups=new HashSet<String>();
        int total=0;
        for(var category:manager.createRecipeCategoryLookup().get().toList()){
            var uid=category.getRecipeType().getUid();
            if(!uid.getNamespace().equals("newworldcore"))continue;
            if(!groups.add(uid.getPath()))throw new AssertionError("Duplicate JEI category "+uid);
            total+=verifyCategory(jei,category);
        }
        if(!groups.equals(EXPECTED.keySet()))throw new AssertionError("Unexpected JEI categories "+groups);
        return total;
    }
    private static <T> int verifyCategory(IJeiRuntime jei,IRecipeCategory<T> category){
        var manager=jei.getRecipeManager();
        var type=category.getRecipeType();
        var factory=jei.getJeiHelpers().getFocusFactory();
        var pages=manager.createRecipeLookup(type).get().toList();
        var id=type.getUid().getPath();
        if(pages.size()!=EXPECTED.getOrDefault(id,-1))throw new AssertionError(id+" count "+pages.size());
        var catalysts=manager.createRecipeCatalystLookup(type).get(VanillaTypes.ITEM_STACK).toList();
        if(catalysts.isEmpty())throw new AssertionError(id+" has no station");
        for(var item:catalysts){
            var focus=factory.createFocus(RecipeIngredientRole.CATALYST,VanillaTypes.ITEM_STACK,item);
            var found=manager.createRecipeLookup(type).limitFocus(List.of(focus)).get().toList();
            if(!found.containsAll(pages))throw new AssertionError("Incomplete station lookup "+item);
        }
        var keys=new HashSet<>();
        for(var page:pages){
            var key=category.getRegistryName(page);
            if(key==null||!keys.add(key))throw new AssertionError("Missing or duplicate key "+key);
            var slots=manager.createRecipeLayoutDrawable(category,page,factory.getEmptyFocusGroup())
                .orElseThrow().getRecipeSlotsView().getSlotViews();
            if(slots.isEmpty())throw new AssertionError("No ingredients "+key);
            for(var slot:slots){
                var values=slot.getItemStacks().toList();
                if(values.isEmpty()||values.stream().anyMatch(ItemStack::isEmpty))throw new AssertionError("Bad slot "+key);
                for(var item:values){
                    var focus=factory.createFocus(slot.getRole(),VanillaTypes.ITEM_STACK,item);
                    if(manager.createRecipeLookup(type).limitFocus(List.of(focus)).get().noneMatch(page::equals))
                        throw new AssertionError("Missing "+slot.getRole()+" lookup for "+item+" in "+key);
                }
            }
        }
        return pages.size();
    }
}
