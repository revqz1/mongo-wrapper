package dev.toolkit.mongo.filter;

import com.mongodb.MongoClientSettings;
import org.bson.BsonDocument;
import org.bson.BsonRegularExpression;
import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerFilterTest {

    private static boolean matches(String prefix, String username) {
        BsonDocument filter = PlayerFilter.where().usernameStartsWith(prefix).build()
                .toBsonDocument(BsonDocument.class, MongoClientSettings.getDefaultCodecRegistry());
        BsonRegularExpression regex = filter.getRegularExpression("username");
        assertEquals("i", regex.getOptions());
        return Pattern.compile(regex.getPattern(), Pattern.CASE_INSENSITIVE).matcher(username).find();
    }

    @Test
    void matchesPrefixIgnoringCase() {
        assertTrue(matches("not", "Notch"));
        assertFalse(matches("otc", "Notch"));
    }

    @Test
    void treatsRegexCharactersLiterally() {
        // Floodgate prefixes Bedrock usernames with a dot
        assertTrue(matches(".", ".BedrockPlayer"));
        assertFalse(matches(".", "Notch"));
        assertFalse(matches(".*", "Notch"));
    }

    @Test
    void acceptsInputThatIsNotAValidRegex() {
        assertFalse(matches("(", "Notch"));
        assertFalse(matches("[", "Notch"));
    }
}
