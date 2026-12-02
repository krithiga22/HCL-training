package Day15.Java_features.src;
import java.util.List;
public record Team(List<String> members) {

    public Team {

        // Defensive copy
        members = List.copyOf(members);
    }
}