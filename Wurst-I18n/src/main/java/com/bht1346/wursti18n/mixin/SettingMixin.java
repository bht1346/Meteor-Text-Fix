package com.bht1346.wursti18n.mixin;

import com.bht1346.wursti18n.WurstI18n;
import net.wurstclient.settings.Setting;
import net.wurstclient.util.text.WText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Wurst 的所有设置项都经过 Setting 构造函数，名称和描述里的硬编码英文
 * 不经过 WurstTranslator，因此在这里按英文原文映射为中文。
 * 只改文本字段，不触碰渲染、网络或实体逻辑。
 */
@Mixin(Setting.class)
public abstract class SettingMixin {
    @Shadow
    private String name;

    @Shadow
    private WText description;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void wursti18n$localize(String name, WText description, CallbackInfo ci) {
        String cnName = WurstI18n.translateName(this.name);
        if (cnName != null && !cnName.equals(this.name)) {
            this.name = cnName;
        }

        if (this.description != null) {
            String cnDesc = WurstI18n.translateDescription(this.description.toString());
            if (cnDesc != null) {
                this.description = WText.literal(cnDesc);
            }
        }
    }
}
