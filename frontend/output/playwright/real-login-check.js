async page => {
  await page.getByPlaceholder('请输入密码').fill('integration-check');
  if (await page.getByRole('checkbox').getAttribute('aria-checked') !== 'true') {
    await page.getByRole('checkbox').click();
    await page.getByRole('checkbox', { checked: true }).waitFor();
  }
  const responsePromise = page.waitForResponse(response => response.url().endsWith('/auth/login'));
  await page.getByRole('button', { name: '登 录' }).click();
  const result = await (await responsePromise).json();
  if (result.code !== 40101) throw new Error('Expected account error, got ' + result.code);
  await page.getByText('账号或密码错误', { exact: true }).waitFor();
  return { realApi: true, code: result.code, displayed: true };
}
