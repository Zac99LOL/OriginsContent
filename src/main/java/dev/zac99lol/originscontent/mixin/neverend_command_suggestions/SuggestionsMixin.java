package dev.zac99lol.originscontent.mixin.neverend_command_suggestions;

import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Suggestions.class)
public abstract class SuggestionsMixin {
    @Mutable
    @Shadow
    @Final
    private List<Suggestion> suggestions;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void originscontent$filter(StringRange range, List<Suggestion> suggestions, CallbackInfo ci) {
        this.suggestions = suggestions.stream().filter(suggestion -> !suggestion.getText().startsWith("liminalpools")).toList();
    }
}
