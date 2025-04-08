package project.websocket;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import project.game.GameRepository;
import project.user.UserRepository;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameImageController {

    private static final String UPLOAD_DIR = "/tmp/uno-images/";

    @Autowired
    private GameImageRepository imageRepository;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GameWebSocketService webSocketService;

    public GameImageController() {
        // Create upload directory if it doesn't exist
        File directory = new File(UPLOAD_DIR);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }

    @GetMapping(value = "/{gameId}/images/{imageId}", produces = MediaType.IMAGE_JPEG_VALUE)
    public byte[] getGameImage(@PathVariable Long gameId, @PathVariable Long imageId) throws IOException {
        GameImage image = imageRepository.findById(imageId).orElseThrow(() ->
                new RuntimeException("Image not found"));

        // Verify game ID matches
        if (!image.getGameId().equals(gameId)) {
            throw new RuntimeException("Image does not belong to this game");
        }

        File imageFile = new File(image.getFilePath());
        return Files.readAllBytes(imageFile.toPath());
    }

    @PostMapping("/{gameId}/images")
    public GameImage uploadGameImage(
            @PathVariable Long gameId,
            @RequestParam("image") MultipartFile imageFile,
            @RequestParam(value = "description", required = false) String description) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("Authentication required");
        }

        String username = auth.getName();

        try {
            // Create directory for game if it doesn't exist
            String gameDir = UPLOAD_DIR + gameId + "/";
            File directory = new File(gameDir);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // Save file with unique name
            String filename = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
            Path filepath = Paths.get(gameDir, filename);
            Files.write(filepath, imageFile.getBytes());

            // Save to database
            GameImage image = new GameImage(gameId, filepath.toString(), username, description);
            GameImage savedImage = imageRepository.save(image);

            // Notify chat that an image was uploaded using the webSocketService
            String message = username + " uploaded an image. View at /api/games/" + gameId + "/images/" + savedImage.getId();
            webSocketService.sendSystemMessage(gameId, message);

            return savedImage;
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image: " + e.getMessage());
        }
    }
    //List images by game Id
    @GetMapping("/{gameId}/images")
    public List<GameImage> getGameImages(@PathVariable Long gameId) {
        return imageRepository.findByGameId(gameId);
    }
}