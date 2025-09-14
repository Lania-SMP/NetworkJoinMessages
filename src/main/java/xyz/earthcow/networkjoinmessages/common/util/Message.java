package xyz.earthcow.networkjoinmessages.common.util;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

public record Message(
        String key,
        TagResolver[] dynamicTags
) {
}
