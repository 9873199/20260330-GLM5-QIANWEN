package com.taskplatform.util;

import com.taskplatform.entity.PointsAccount;
import com.taskplatform.entity.PointsTransaction;
import com.taskplatform.entity.User;
import com.taskplatform.mapper.UserMapper;
import com.taskplatform.vo.PointsAccountVO;
import com.taskplatform.vo.PointsTransactionVO;
import org.springframework.beans.BeanUtils;

/**
 * 积分相关转换工具类
 */
public class PointsConversionUtil {

    /**
     * 转换为交易VO
     */
    public static PointsTransactionVO convertToVO(PointsTransaction transaction, UserMapper userMapper) {
        if (transaction == null) {
            return null;
        }

        PointsTransactionVO vo = new PointsTransactionVO();
        BeanUtils.copyProperties(transaction, vo);

        // 设置业务类型描述
        switch (transaction.getBizType()) {
            case 1: vo.setBizTypeDesc("充值"); break;
            case 2: vo.setBizTypeDesc("提现"); break;
            case 3: vo.setBizTypeDesc("冻结"); break;
            case 4: vo.setBizTypeDesc("解冻"); break;
            case 5: vo.setBizTypeDesc("互转"); break;
            case 6: vo.setBizTypeDesc("任务奖励"); break;
            default: vo.setBizTypeDesc("未知");
        }

        // 查询对方用户信息
        if (transaction.getTargetUserId() != null) {
            User targetUser = userMapper.selectById(transaction.getTargetUserId());
            if (targetUser != null) {
                vo.setTargetUserNickname(targetUser.getNickname());
            }
        }

        return vo;
    }

    /**
     * 转换为账户VO
     */
    public static PointsAccountVO convertToAccountVO(PointsAccount account) {
        if (account == null) {
            return null;
        }

        PointsAccountVO vo = new PointsAccountVO();
        BeanUtils.copyProperties(account, vo);

        return vo;
    }
}