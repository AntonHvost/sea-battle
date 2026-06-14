package service;

import com.fasterxml.jackson.databind.ObjectMapper;
import config.GameConstant;
import ioc.annotiation.Component;
import model.GameRecord;

import java.nio.file.Path;
import java.util.UUID;

@Component
public class ReplayService {
    private Path dir = GameConstant.GAME_LOG_DIR;
    private final ObjectMapper mapper = new ObjectMapper();
}
