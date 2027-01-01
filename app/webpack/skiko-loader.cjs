// SKIKO-1230: JavaScriptCore can pass zeros instead of coordinates from
// Kotlin/Wasm into Skia after optimizing Skiko's generated forwarders.
module.exports = function (source) {
    const forwarder = /^export let (\w+) = (\(\.\.\.a\) => \(\1 = loadedWasm\._\["\1"\]\)\(\.\.\.a\))$/gm;
    let replaced = 0;
    const result = source.replace(forwarder, (_, name, original) => {
        replaced++;
        // The empty finally deliberately prevents the faulty optimization.
        return 'export let ' + name + ' = useWebKitCalls ? ' +
            '(...a) => { try { return loadedWasm._["' + name + '"](...a) } finally {} }' +
            ' : ' + original + ';';
    });
    if (!replaced || replaced !== (source.match(/^export let /gm) || []).length) {
        throw new Error('Skiko-Exporte geändert. WebKit-Korrektur für SKIKO-1230 überprüfen.');
    }
    return 'const useWebKitCalls = globalThis.houseWebKitFrames === true;\n' + result;
};
