const fs = require('fs-extra');
const path = require('path');
const umiconfig = require('../.umirc.js');

const appName = 'businessweb';
const BUILD_PATH = '/';

const { base, routes } = umiconfig;

const vroutes = [];

routes.forEach((item) => {
  const p = item.path.substr(1);
  if (p) {
    vroutes.push(p);
  }
});

const htmlData = `
<!DOCTYPE html>
<html>
  <head>
    <meta charset="utf-8" />
    <script>
      const base = '${base}';
      const origin = location.origin;
      const pathname = location.pathname;
      let reactPath = pathname.replace(base, '');
      reactPath = reactPath.replace('/index.html', '');
      window.location = origin + base + '/index.html#' + reactPath;
    </script>
  </head>
  <body>
  </body>
</html>
`;

const createHtml = (item) => {
  const p = path.join(process.cwd(), `${BUILD_PATH}/${item}`);
  fs.ensureDirSync(p);
  fs.writeFileSync(path.join(p, 'index.html'), htmlData, {
    encoding: 'utf8',
  });
};

vroutes.forEach((item) => createHtml(item));
