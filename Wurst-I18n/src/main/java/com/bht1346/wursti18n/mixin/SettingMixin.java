package com.bht1346.wursti18n.mixin;

import com.bht1346.wursti18n.WurstI18n;
import net.wurstclient.util.text.WText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Wurst 的所有设置项都经过 Setting 构造函数，名称和描述里的硬编码英文
 * 不经过 WurstTranslator，因此在这里按英文原文映射为中文。
 *
 * 在构造入口的 Objects.requireNonNull 调用处替换参数：最终由 <init> 自身
 * 把中文写进 final 字段，既不会触发 IllegalAccessError，也能保证 getName()
 * 作为设置文件键名与命令名时与界面显示一致。
 *
 * requireNonNull 的泛型擦除后参数类型为 Object，handler 入参/返回类型必须为 Object。
 */
@Mixin(net.wurstclient.settings.Setting.class)
public abstract class SettingMixin {
    @ModifyArg(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/Objects;requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;",
            ordinal = 0
        ),
        index = 0
    )
    private Object wursti18n$localizeName(Object name) {
        if (!(name instanceof String)) return name;
        return WurstI18n.translateName((String) name);
    }

    @ModifyArg(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/Objects;requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;",
            ordinal = 1
        ),
        index = 0
    )
    private Object wursti18n$localizeDescription(Object description) {
        if (!(description instanceof WText)) return description;
        String cn = WurstI18n.translateDescription(description.toString());
        return cn == null ? description : WText.literal(cn);
    }
}
