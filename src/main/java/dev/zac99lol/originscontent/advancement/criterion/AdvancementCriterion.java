package dev.zac99lol.originscontent.advancement.criterion;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.zac99lol.originscontent.OriginsContent;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.advancement.criterion.AbstractCriterionConditions;
import net.minecraft.predicate.entity.AdvancementEntityPredicateDeserializer;
import net.minecraft.predicate.entity.AdvancementEntityPredicateSerializer;
import net.minecraft.predicate.entity.LootContextPredicate;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class AdvancementCriterion extends AbstractCriterion<AdvancementCriterion.Conditions> {
    public static final AdvancementCriterion INSTANCE = new AdvancementCriterion();

    private static final Identifier ID = OriginsContent.id("advancement");

    @Override
    protected Conditions conditionsFromJson(JsonObject obj, LootContextPredicate playerPredicate, AdvancementEntityPredicateDeserializer predicateDeserializer) {
        Identifier advancement = new Identifier(obj.get("advancement").getAsString());
        return new Conditions(playerPredicate, advancement);
    }

    public void trigger(ServerPlayerEntity player, Advancement advancement) {
        this.trigger(player, conditions -> conditions.matches(advancement));
    }

    @Override
    public Identifier getId() {
        return ID;
    }

    public static class Conditions extends AbstractCriterionConditions {
        private final Identifier advancement;

        public Conditions(LootContextPredicate predicate, Identifier advancement) {
            super(ID, predicate);
            this.advancement = advancement;
        }

        @Override
        public JsonObject toJson(AdvancementEntityPredicateSerializer predicateSerializer) {
            JsonObject jsonObject = super.toJson(predicateSerializer);
            jsonObject.add("advancement", new JsonPrimitive(advancement.toString()));
            return jsonObject;
        }

        public boolean matches(Advancement advancement) {
            return advancement.getId().equals(this.advancement);
        }
    }
}
