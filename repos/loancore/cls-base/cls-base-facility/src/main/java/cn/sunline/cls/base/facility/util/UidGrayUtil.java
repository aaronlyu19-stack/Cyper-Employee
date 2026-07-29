package cn.sunline.cls.base.facility.util;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * @author yuyizhao
 */
public class UidGrayUtil {

    public static boolean gray(List<String> uidPrefixs, String uid) {
        if (CollectionUtils.isEmpty(uidPrefixs) || StringUtils.isBlank(uid)) {
            return true;
        }
        return uidPrefixs.stream().anyMatch(uid::startsWith);
    }

    public static boolean grayV2(List<String> uidPrefixs, String uid) {
        if (CollectionUtils.isEmpty(uidPrefixs)) {
            return true;
        }
        if (StringUtils.isBlank(uid)) {
            return false;
        }
        return uidPrefixs.stream().anyMatch(uid::startsWith);
    }

    public static boolean grayV3(List<String> uidPrefixs, List<String> uids) {
        if (CollectionUtils.isEmpty(uidPrefixs)) {
            return true;
        }
        if (CollectionUtils.isEmpty(uids)) {
            return false;
        }
        for (String uid : uids) {
            boolean gray = grayV2(uidPrefixs, uid);
            if (gray) {
                return true;
            }
        }
        return false;
    }
}
