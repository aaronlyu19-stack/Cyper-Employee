
/** 获取窗口信息 */
export const getWindowInfo = () => {
  const info = {
    /** 设备像素比 */
    pixelRatio: window.devicePixelRatio,
    /** 屏幕宽度，单位px */
    screenWidth: window.screen.width,
    /** 屏幕高度，单位px */
    screenHeight: window.screen.height,
    /** 可使用窗口宽度，单位px */
    windowWidth: document.documentElement.clientWidth,
    /** 可使用窗口高度，单位px */
    windowHeight: document.documentElement.clientHeight,
    /** 状态栏的高度，单位px */
    statusBarHeight: NaN,
    /** 在竖屏正方向下的安全区域 */
    safeArea: {
      bottom: 0,
      height: 0,
      left: 0,
      right: 0,
      top: 0,
      width: 0
    }
  }

  return info
}

/** 获取设备设置 */
export const getSystemSetting = () => {
  const isLandscape = window.screen.width >= window.screen.height
  const info = {
    /** 设备方向 */
    deviceOrientation: isLandscape ? 'landscape' : 'portrait'
  }

  return info
}


/** 获取微信APP基础信息 */
export const getAppBaseInfo = () => {
  let isDarkMode = false
  if (window.matchMedia?.('(prefers-color-scheme: dark)').matches) {
    isDarkMode = true
  }

  const info = {
    /** 系统当前主题，取值为light或dark，全局配置"darkmode":true时才能获取，否则为 undefined （不支持小游戏） */
    theme: isDarkMode ? 'dark' : 'light'
  }

  return info
}

/** 获取系统信息 */
export const getSystemInfoSync = () => {
  const windowInfo = getWindowInfo()
  const systemSetting = getSystemSetting()
  const appBaseInfo = getAppBaseInfo()
  

  const info = {
    ...windowInfo,
    ...systemSetting,
    
    ...appBaseInfo,
  }

  return info
}
