// Kotlin places webpack.config.js in build/wasm/packages/<module>.
config.module.rules.push({
    test: /[/\\]skiko\.mjs$/,
    loader: require('path').resolve(__dirname, '../../../../app/webpack/skiko-loader.cjs')
});
