package cn.caijiajia.fundcore.util.substitutor;

import org.apache.commons.lang.text.StrLookup;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.Map;

/**
 * @author chenlong
 * @title: FormatStrLookup
 * @date 2019-04-16 10:12
 */
public class FormatStrLookup extends StrLookup {

    private final Map map;

    /**
     * Creates a new instance backed by a Map.
     *
     * @param map the map of keys to values, may be null
     */
    FormatStrLookup(Map map) {
        this.map = map;
    }

    @Override
    public String lookup(final String key) {
        if (CollectionUtils.isEmpty(map)) {
            return null;
        }
        Object obj = null;
        if (StringUtils.isNotEmpty(key)) {
            obj = SubstitutorLookupWrap.lookup(key, map);
        } else {
            obj = map.get(key);
        }

        return obj == null ? "" : obj.toString();
    }


}
