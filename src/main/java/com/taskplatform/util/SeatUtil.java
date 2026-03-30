package com.taskplatform.util;

import java.util.HashMap;
import java.util.Map;

/**
 * 座位工具类
 * 处理座位位置与索引的映射转换
 */
public final class SeatUtil {

    private static final Map<String, Integer> SEAT_INDEX_MAP = new HashMap<>();
    private static final Map<Integer, String> SEAT_POSITION_MAP = new HashMap<>();

    static {
        SEAT_INDEX_MAP.put("north", 0);
        SEAT_INDEX_MAP.put("east", 1);
        SEAT_INDEX_MAP.put("south", 2);
        SEAT_INDEX_MAP.put("west", 3);

        SEAT_POSITION_MAP.put(0, "north");
        SEAT_POSITION_MAP.put(1, "east");
        SEAT_POSITION_MAP.put(2, "south");
        SEAT_POSITION_MAP.put(3, "west");
    }

    private SeatUtil() {
        // 工具类禁止实例化
    }

    /**
     * 获取座位索引
     *
     * @param position 座位位置
     * @return 座位索引
     */
    public static Integer getIndex(String position) {
        return SEAT_INDEX_MAP.get(position);
    }

    /**
     * 获取座位位置
     *
     * @param index 座位索引
     * @return 座位位置
     */
    public static String getPosition(Integer index) {
        return SEAT_POSITION_MAP.get(index);
    }

    /**
     * 获取座位中文名称
     *
     * @param position 座位位置
     * @return 中文名称
     */
    public static String getChineseName(String position) {
        switch (position) {
            case "north": return "北";
            case "south": return "南";
            case "west": return "西";
            case "east": return "东";
            default: return position;
        }
    }

    /**
     * 验证座位位置是否有效
     *
     * @param position 座位位置
     * @return 是否有效
     */
    public static boolean isValidPosition(String position) {
        return SEAT_INDEX_MAP.containsKey(position);
    }

    /**
     * 获取所有座位位置
     *
     * @return 座位位置数组
     */
    public static String[] getAllPositions() {
        return new String[]{"north", "east", "south", "west"};
    }
}
