package cn.caijiajia.repayfront.middleware.magic;

import cn.caijiajia.repayfront.middleware.magic.dto.MagicTagComponent;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/3/3
 */
public interface IMagicQuery {

    List<MagicTagComponent> magicTagList(String magicTagKey);

    List<Pair<String, Boolean>> magicTagContained(String uid, List<String> magicKeyList);
}
