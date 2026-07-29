package cn.caijiajia.fundcore.constant.common;

import com.google.common.collect.Lists;

import java.util.List;

public final class OcrInfoConst {
    public static final String ID_CARD_FONT = "idCardFont";

    public static final String ID_CARD_FRONT = "idCardFront";

    public static final String ID_CARD_BACK = "idCardBack";

    public static final String LIVE_PHOTO=  "livePhoto";

    public static final String LIVE_PHOTOS= "livePhotos";

    public static final String BUCKET_NAME = "bucketName";

    public static List<String> PHOTO_NAMES = Lists.newArrayList(ID_CARD_FRONT, ID_CARD_BACK, LIVE_PHOTO);
}
