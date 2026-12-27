package com.avalon.calculator

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge

class MainActivity : TauriActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)

    // Botão físico / gesto Voltar do Android: o app é uma SPA sem
    // histórico de navegação na WebView, então o padrão herdado do
    // TauriActivity (voltar na WebView se houver, senão finish()) sempre
    // encerrava o app, mesmo com um painel/menu interno aberto.
    //
    // Antes de deixar o Voltar seguir o padrão do sistema, perguntamos à
    // pilha de navegação em JS (src/android-back-stack.js) se algum
    // painel está aberto. Se sim, ela mesma fecha o item no topo da pilha
    // — respeitando a ordem real de abertura — e devolvemos o evento como
    // consumido. Só deixamos o comportamento padrão (minimizar/encerrar o
    // app) acontecer quando a pilha está vazia, ou seja, na tela principal.
    val backCallback = object : OnBackPressedCallback(true) {
      override fun handleOnBackPressed() {
        val webView = findWebView(window.decorView)
        if (webView == null) {
          passThroughDefaultBack(this)
          return
        }
        webView.evaluateJavascript(
          "(window.AndroidBackStack && window.AndroidBackStack.closeTop()) === true"
        ) { result ->
          if (result != "true") passThroughDefaultBack(this)
        }
      }
    }
    onBackPressedDispatcher.addCallback(this, backCallback)
  }

  /** Desabilita este callback por um instante para o dispatcher seguir
   * para o próximo callback registrado ou para o comportamento padrão do
   * sistema (minimizar o app), sem recursão no próprio callback. */
  private fun passThroughDefaultBack(callback: OnBackPressedCallback) {
    callback.isEnabled = false
    onBackPressedDispatcher.onBackPressed()
    callback.isEnabled = true
  }

  /** O Tauri/Wry não expõe publicamente a instância da WebView na
   * Activity; ela é uma view comum na árvore da janela, então localizamos
   * por tipo (android.webkit.WebView, do qual a WebView do Wry herda). */
  private fun findWebView(view: View): WebView? {
    if (view is WebView) return view
    if (view is ViewGroup) {
      for (i in 0 until view.childCount) {
        val found = findWebView(view.getChildAt(i))
        if (found != null) return found
      }
    }
    return null
  }
}
