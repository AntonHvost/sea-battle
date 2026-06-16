package service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import config.GameConstant;
import ioc.annotiation.Component;
import domain.model.GameRecord;
import domain.model.GameState;
import util.BoardUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@Component
public class LogGameService {


    private final ObjectMapper objectMapper;

    public LogGameService() {
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .enable(SerializationFeature.INDENT_OUTPUT)
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }



    public GameRecord save(GameState state, String mode) {
        try {
            if(!Files.isDirectory(GameConstant.GAME_LOG_DIR)) {
                Files.createDirectories(GameConstant.GAME_LOG_DIR);
            }

            LocalDateTime endTime = state.getEndTime() != null ? state.getEndTime() : LocalDateTime.now();
            state.setEndTime(endTime);

            GameRecord record = new GameRecord(
                    UUID.randomUUID().toString(),
                    mode,
                    state.getPlayer1().getUsername(),
                    state.getPlayer2().getUsername(),
                    state.getWinner() == null ? null : state.getWinner().getUsername(),
                    state.getStartTime(),
                    endTime,
                    BoardUtil.copyCells(state.getPlayer1().getCheckerboard()),
                    BoardUtil.copyCells(state.getPlayer2().getCheckerboard()),
                    state.getMoveHistory()
            );

            objectMapper.writeValue(getFile(record.getId()).toFile(), record);
            return record;
        } catch (IOException e) {
            throw new RuntimeException("Ошибка в сохранении игры", e);
        }
    }

    public List<GameRecord> findAll() {
        if (!Files.exists(GameConstant.GAME_LOG_DIR)) {
            return List.of();
        }

        try (Stream<Path> files = Files.list(GameConstant.GAME_LOG_DIR)) {
            return files
                    .filter(path -> path.getFileName().toString().endsWith(".json"))
                    .map(this::read)
                    .sorted(Comparator.comparing(GameRecord::getEndTime, Comparator.nullsLast(Comparator.reverseOrder())))
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения списка игр", e);
        }
    }

    public GameRecord findById(String id) {
        Path file = getFile(id);
        if (!Files.exists(file)) {
            return null;
        }
        return read(file);
    }

    public boolean delete(String id) {
        try {
            return Files.deleteIfExists(getFile(id));
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete game", e);
        }
    }

    private GameRecord read(Path file) {
        try {
            return objectMapper.readValue(file.toFile(), GameRecord.class);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read game file: " + file, e);
        }
    }

    private Path getFile(String id) {
        return GameConstant.GAME_LOG_DIR.resolve(id + ".json");
    }
}
