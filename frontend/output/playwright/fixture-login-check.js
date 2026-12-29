async page => {
  let user, token, logins = 0, restores = 0, logouts = 0;
  await page.route('**/api/fxh/v1/auth/**', async route => {
    const request = route.request();
    const endpoint = new URL(request.url()).pathname.split('/').pop();
    let data;
    if (endpoint === 'login') {
      const body = request.postDataJSON();
      if (body.loginType !== 'password' || !body.agreementAccepted) throw new Error('Invalid login request');
      user = {
        userId: 1, role: body.role, realName: '联调测试账号',
        roleName: body.role === 'terminal' ? '终端门店' : '促销员',
        maskedPhone: '138****0000'
      };
      token = 'fixture-' + body.role;
      data = { token, expireIn: 7200, user };
      logins++;
    } else {
      if (request.headers().jwt !== token) throw new Error('Missing jwt header');
      if (endpoint === 'me') { data = user; restores++; }
      else if (endpoint === 'logout') { data = {}; logouts++; }
      else throw new Error('Unexpected endpoint');
    }
    await route.fulfill({ json: { code: 0, message: 'success', data } });
  });
  for (const role of ['terminal', 'promoter']) {
    await page.getByText(role === 'terminal' ? '终端登录' : '促销员登录', { exact: role === 'terminal' }).click();
    await page.getByPlaceholder('请输入手机号').fill('13800000000');
    await page.getByPlaceholder('请输入密码').fill('fixture-password');
    if (await page.getByRole('checkbox').getAttribute('aria-checked') !== 'true') {
      await page.getByRole('checkbox').click();
      await page.getByRole('checkbox', { checked: true }).waitFor();
    }
    await page.getByRole('button', { name: '登 录' }).click();
    await page.waitForURL('**/#/home');
    await page.reload();
    await page.getByText('首页骨架', { exact: true }).waitFor();
    await page.goto('http://127.0.0.1:18081/#/mine');
    await page.getByText('联调测试账号', { exact: true }).waitFor();
    await page.getByText((role === 'terminal' ? '终端门店' : '促销员') + ' · 138****0000', { exact: true }).waitFor();
    await page.screenshot({ path: 'output/playwright/' + role + '-mine.png', fullPage: true });
    await page.getByText('切换身份 / 退出登录', { exact: true }).click();
    await page.getByRole('button', { name: '确认', exact: true }).click();
    await page.waitForURL('**/#/login');
    await page.goto('http://127.0.0.1:18081/#/home');
    await page.waitForURL('**/#/login');
  }
  if (logins !== 2 || logouts !== 2 || restores < 2) throw new Error('Incomplete browser flow');
  await page.unroute('**/api/fxh/v1/auth/**');
  return { mockResponses: true, logins, restores, logouts, protectedRouteRedirect: true };
}
