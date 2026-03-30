package com.taskplatform.util;

/**
 * 经纬度距离计算工具类 使用Haversine公式计算球面距离
 */
public class DistanceUtil {

  // 地球半径（单位：公里）
  private static final double EARTH_RADIUS = 6371.0;

  /**
   * 计算两个经纬度之间的距离
   * 
   * @param lat1 第一个点的纬度
   * @param lon1 第一个点的经度
   * @param lat2 第二个点的纬度
   * @param lon2 第二个点的经度
   * @return 距离（公里）
   */
  public static double distance(double lat1, double lon1, double lat2, double lon2) {
    // 将经纬度转换为弧度
    double lat1Rad = Math.toRadians(lat1);
    double lon1Rad = Math.toRadians(lon1);
    double lat2Rad = Math.toRadians(lat2);
    double lon2Rad = Math.toRadians(lon2);

    // 计算差值
    double deltaLat = lat2Rad - lat1Rad;
    double deltaLon = lon2Rad - lon1Rad;

    // Haversine公式
    double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
        + Math.cos(lat1Rad) * Math.cos(lat2Rad) * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);

    double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

    // 距离（公里）
    return EARTH_RADIUS * c;
  }

  /**
   * 计算距离（可指定单位）
   * 
   * @param lat1 纬度1
   * @param lon1 经度1
   * @param lat2 纬度2
   * @param lon2 经度2
   * @param unit 单位：K-公里，M-米，N-海里
   * @return 距离
   */
  public static double distance(double lat1, double lon1, double lat2, double lon2, String unit) {
    double distance = distance(lat1, lon1, lat2, lon2);

    switch (unit.toUpperCase()) {
      case "M": // 米
        return distance * 1000;
      case "N": // 海里
        return distance * 0.5399568;
      case "K": // 公里
      default:
        return distance;
    }
  }

  /**
   * 判断一个点是否在另一个点的指定半径内
   * 
   * @param lat1 中心点纬度
   * @param lon1 中心点经度
   * @param lat2 目标点纬度
   * @param lon2 目标点经度
   * @param radius 半径（公里）
   * @return 是否在半径内
   */
  public static boolean isWithinRadius(double lat1, double lon1, double lat2, double lon2,
      double radius) {
    return distance(lat1, lon1, lat2, lon2) <= radius;
  }
}
