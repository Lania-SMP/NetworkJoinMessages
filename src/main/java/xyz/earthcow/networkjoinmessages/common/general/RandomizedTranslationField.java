package xyz.earthcow.networkjoinmessages.common.general;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import lombok.val;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Getter
@ToString
@Builder
public class RandomizedTranslationField {

    @Builder.Default
    private String staticMessage = "";
    @Builder.Default
    private List<String> options = new ArrayList<>();

    public String getMessage() {
        if (!staticMessage.isBlank()) {
            return staticMessage;
        }
        return getRandomOption(options);
    }

    private String getRandomOption(List<String> messageList) {
        if (messageList.isEmpty()) {
            return "";
        } else if (messageList.size() == 1) {
            return messageList.getFirst();
        }

        val random = new Random();
        int randomIndex = random.nextInt(messageList.size());
        return messageList.get(randomIndex);
    }
}
