package cn.caijiajia.customercenter.base.util;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * 校验工具类
 *
 * @author 黄士民
 * @date 2024/5/8 21:17
 */
@UtilityClass
public class ValidatorUtil {

    private static final List<String> areaPrefixList = Lists.newArrayList("+86");

    private static final String phoneRegex = "[\\d- ]+";

    /**
     * 验证手机号的格式
     */
    public static String checkPhone(String phone) {
        if (StringUtils.isBlank(phone)) {
            throw new CjjClientException(400, "号码不能为空");
        }


        //去掉类似+86的前缀
        for (String areaPrefix : areaPrefixList) {
            if (phone.startsWith(areaPrefix)) {
                phone = phone.replace(areaPrefix, "");
            }
        }

        //校验手机号的格式
        if (!phone.matches(phoneRegex)) {
            throw new CjjClientException(400, "号码格式不正确");
        }

        return phone;
    }

    /**
     * 检验 原始值与期望值是否一致，不一致才去更新（期望值为空，也会更新）
     *
     * @param originValue    原始值（新的值）
     * @param expectedValue  期望值（数据库中的值）
     * @param updateConsumer 函数接口更新数据
     */
    public void checkMatchOrUpdate(String originValue, String expectedValue, Consumer<String> updateConsumer) {
        Optional.ofNullable(originValue).filter(s -> !s.equalsIgnoreCase(expectedValue)).ifPresent(updateConsumer);
    }

}
