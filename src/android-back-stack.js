/**
 * Avalon Calculator — pilha de navegação para o botão/gesto Voltar do Android.
 *
 * O app é uma SPA sem History API: cada painel/tela sobreposta (menu,
 * histórico, meta, caixa, datas, configurações) é só um elemento com classe
 * "open". Para o Voltar do Android fechar o elemento certo — o que está no
 * TOPO da navegação, respeitando a ordem real de abertura — cada módulo
 * registra aqui sua função de fechamento ao abrir, e se remove ao fechar
 * (por qualquer caminho: botão próprio, "✕" ou clique no backdrop).
 *
 * MainActivity.kt chama window.AndroidBackStack.closeTop() a cada Voltar.
 * Se retornar true, algo foi fechado (consome o evento). Se retornar false,
 * a pilha está vazia (tela principal) e o Android segue com o padrão do
 * sistema (minimizar o app).
 */
(function () {
  const stack = [];

  function push(id, closeFn) {
    // Evita duplicar a mesma tela na pilha se abrir de novo sem ter
    // passado pelo fechamento (ex.: reabrir o mesmo módulo).
    remove(id);
    stack.push({ id, close: closeFn });
  }

  function remove(id) {
    const idx = stack.findIndex((entry) => entry.id === id);
    if (idx !== -1) stack.splice(idx, 1);
  }

  function closeTop() {
    const top = stack.pop();
    if (!top) return false;
    top.close();
    return true;
  }

  window.AndroidBackStack = { push, remove, closeTop };
})();
