import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.storyverse.client.model.Notification;
import com.storyverse.client.utils.LocalDateTimeAdapter;
import java.time.LocalDateTime;

public class NotificationTest {
    public static void main(String[] args) {
        Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .create();
            
        // Simulate server response
        String json = "{\"id\":1,\"type\":\"rating\",\"message\":\"Test rated chapter\",\"story_id\":5,\"chapter_id\":10,\"is_read\":false}";
        
        Notification notif = gson.fromJson(json, Notification.class);
        
        System.out.println("Notification ID: " + notif.getId());
        System.out.println("Type: " + notif.getType());
        System.out.println("Related Story ID: " + notif.getRelatedStoryId());
        System.out.println("Related Chapter ID: " + notif.getRelatedChapterId());
    }
}
