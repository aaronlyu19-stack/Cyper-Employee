/**
 * 渲染组件的类型及中文名称注释
 * 使用后端返回的组件列表中的componentType 和label  进行开发
 *
 * 第一屏就需要渲染的组件 FIXED_COMPONENT_TYPE_KEYS
 */

const COMPONENT_TYPE = {
  COMPONENT_TYPE_KEYS: {
    BANNER: 'BANNER', // 轮播图
    BULLETIN_BOARD: 'BULLETIN_BOARD_V2', // 公告
    FINANCIAL_CARD_V2: 'FINANCIAL_CARD_V2', // 金融卡片
    IMAGE: 'IMAGE', // 图片
    MGM_NAVIGATION_BAR: 'MGM_NAVIGATION_BAR', // 导航栏
    SHORTCUT_ENTRY: 'SHORTCUT_ENTRY', // 快捷入口
    SPACE_LINE: 'SPACE_LINE', // 间隔线
    TITLE_BAR: 'TITLE_BAR', // 标题栏
  },
  FIXED_COMPONENT_TYPE_KEYS: {
    BACKGROUND: 'BACKGROUND', // 背景图
    POPUP_V2: 'POPUP_V2', // 弹窗
  },
};

export default COMPONENT_TYPE;
