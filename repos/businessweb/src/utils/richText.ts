import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';

// 设计稿宽度
const DESIGN_WIDTH = 375;

// 转换 px 单位到 vw
export const transformPx2vw = (px) => {
  px = parseFloat(px);

  // 小于等于 1 时不转换
  if (px <= 1) {
    return `${px}px`;
  }

  // 保留 5 位小数
  return `${((px / DESIGN_WIDTH) * 100).toFixed(5)}vw`;
};

/**
 * @description 格式化类HTML标签 http://wiki.caijj.net/pages/viewpage.action?pageId=1541353
 * @param richText {string}
 * @param px2vw {boolean} 是否将富文本中的单位转成 vw（代码中的 px 都会在打包时转成 vw，若富文本中设置了 font-size，会在非 375 的屏幕上有大小差异，可通过 px2vw 参数抹平差异）
 * @return string
 */
export const formatRichText = (richText = '', px2vw = false): string => {
  if (!richText) {
    return '';
  }

  const reg = /<font [a-zA-Z\d=#\s"']+\s?>/;
  const regGlobal = /<font [a-zA-Z\d=#\s"']+\s?>/g;
  const domWithAttrList = richText.match(regGlobal);
  if (!domWithAttrList) {
    return richText;
  }

  domWithAttrList.forEach((dom) => {
    const attrList = dom.split(' ');
    let updateDom = attrList.shift();
    updateDom += ' style="';
    attrList.forEach((attr) => {
      const attrVal = attr.split('=');

      if (attrVal.length > 1) {
        attrVal[1] = attrVal[1].replace(/["'>]/g, '');
        if (attrVal[0] === 'size') {
          attrVal[0] = 'font-size';

          if (px2vw) {
            attrVal[1] = transformPx2vw(attrVal[1]);
          } else {
            attrVal[1] += 'px';
          }
        }
        if (attrVal[0] === 'color') {
          attrVal[0] = 'color';
          attrVal[1] = attrVal[1].includes('#') ? attrVal[1] : `#${attrVal[1]}`;
        }

        updateDom += `${attrVal[0]}:${attrVal[1]};`;
      }
    });
    updateDom += '">';
    richText = richText.replace(reg, updateDom);
  });

  return richText
    .replace(/<underline>/g, '<span style="text-decoration: underline">')
    .replace(/<\/underline>/g, '</span>')
    .replace(/<bold>/g, '<b>')
    .replace(/<\/bold>/g, '</b>')
    .replace(/<number>/g, '<span style="font-family: shuhe-regular">')
    .replace(/<\/number>/g, '</span>')
    .replace(/<strike>/g, '<span style="text-decoration: line-through">')
    .replace(/<\/strike>/g, '</span>')
    .replace(/<font/g, '<span')
    .replace(/<\/font>/g, '</span>')
    .replace(/<\s+img/g, '<img');
};

/**
 * @description: 移除富文本中的标签
 * @param {string} str
 * @return {string}
 */
export const removeHtmlTags = (str: string) => {
  if (typeof str !== 'string') return '';
  return str.replace(/<[^>]*>/g, '');
};

/**
 * 富文本的地方，都需要加上此段代码
 * 全局添加 点击监听
 * 富文本中配置 <a><span></span></a>时需要拦截，并使用openUrl
 */
export const onRichTextClick = async (
  e,
  stopPropagation?: boolean,
  beginFlow?: boolean,
  callback?: (params: {
    /** 点击的链接 */
    link: string;
    /** 点击链接的文案 */
    text: string;
  }) => void,
) => {
  let el = e.target;
  while (el?.tagName !== 'A') {
    el = el?.parentNode;

    if (el?.tagName === 'BODY') {
      el = null;
      break;
    }
  }
  if (!el) {
    return;
  }
  // 点击了 a 标签
  e.preventDefault();
  stopPropagation && e.stopPropagation();
  const { href, innerText } = el;

  if (callback) {
    callback({ link: href, text: innerText });
    await sleep(100);
  }
  const newUrl = joinQueryToUrl(href);

  if (newUrl) {
    if (beginFlow) {
      // mPaaS容器中beginFlow，dmlife容器completeFlow，这种场景，Android中需要schema地址打开，iOS中需要http地址打开（schema地址打开时completeFlow会无效）
      // 此处判断在iOS中且是schema地址时，获取到原始http地址跳转
      let url = href;
      const matchSchemaUrl =
        /(huanbei|dmlife):\/\/(lc\/)?wm\?relativeUrl=(.*)/.exec(href);
      if (device.ios && matchSchemaUrl) {
        url = decodeURIComponent(matchSchemaUrl[3]);
      }
      ShuheAPI.openUrl(url, null, {
        beginFlow: true,
      });
    } else {
      ShuheAPI.openUrl(href);
    }
  }
};

/**
 * @description: 拼接参数
 */
const joinQueryToUrl = (url) => {
  if (!url) {
    return url;
  }
  const commonObj = ShuheAPI.commonObj || {};

  const queryStr = Object.entries(commonObj)
    ?.map(([key, value]) => `${key}=${value}`)
    .join('&');

  return url.indexOf('?') > -1 ? `${url}&${queryStr}` : `${url}?${queryStr}`;
};

/**
 * 从html文本中提取文字
 * @param richText
 * @returns
 */
export function extractTextFromHTML(richText) {
  const htmlString = formatRichText(richText);
  const div = document.createElement('div');
  div.innerHTML = htmlString;
  return div.textContent || div.innerText || '';
}

/**
 * 暂停执行指定的毫秒数。
 *
 * @param ms - 暂停的毫秒数。
 * @returns 一个 Promise，当暂停时间结束后 resolve。
 */
export function sleep(ms: number) {
  return new Promise((resolve) => {
    setTimeout(resolve, ms);
  });
}
