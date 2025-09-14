package xyz.earthcow.networkjoinmessages.common.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import xyz.earthcow.networkjoinmessages.common.abstraction.CoreCommandSender;
import xyz.earthcow.networkjoinmessages.common.abstraction.CorePlayer;

import java.util.HashMap;
import java.util.Map;

@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class MessageContext {

    @Nullable
    private CoreCommandSender target;

    @NotNull
    private String serverFrom;

    @NotNull
    private String serverTo;

    private boolean silent;

    @NotNull
    private Map<String, String> additional;

    public MessageContext(CorePlayer target, String from, String to, boolean silent) {
        this(target, from, to, silent, new HashMap<>());
    }

}
