package com.taskplatform.util;

import java.util.HashMap;
import java.util.Map;
import com.taskplatform.entity.Task;
import com.taskplatform.exception.BusinessException;

/**
 * Utility class for task participation seat management
 */
public class TaskParticipationUtil {
    
    // Seat mapping constants
    public static final Map<String, Integer> SEAT_INDEX_MAP = new HashMap<>();
    public static final Map<Integer, String> SEAT_POSITION_MAP = new HashMap<>();
    
    static {
        SEAT_INDEX_MAP.put("north", 0);
        SEAT_INDEX_MAP.put("south", 1);
        SEAT_INDEX_MAP.put("west", 2);
        SEAT_INDEX_MAP.put("east", 3);
        
        SEAT_POSITION_MAP.put(0, "north");
        SEAT_POSITION_MAP.put(1, "south");
        SEAT_POSITION_MAP.put(2, "west");
        SEAT_POSITION_MAP.put(3, "east");
    }
    

    

}