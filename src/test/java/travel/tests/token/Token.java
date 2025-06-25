// travel/security/Token.java
package travel.tests.token;

import lombok.Getter;

@Getter
public class Token {
    private final String username;

    public Token(String username) {
        this.username = username;
    }

}
