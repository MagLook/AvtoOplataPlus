package com.allfuel.autooplata.fragments.payment

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.http.SslError
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.allfuel.autooplata.databinding.FragmentWebPaymentBinding
import com.allfuel.autooplata.repository.Repository
import com.allfuel.autooplata.viewmodels.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class WebPaymentFragment : Fragment() {
    private lateinit var binding: FragmentWebPaymentBinding

    @Inject
    lateinit var repository: Repository
    private val model: MainViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentWebPaymentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            val emitent = model.selectedStation.emitent.id
            val id = model.selectedStation.origin_id
            val cardEmitent = model.selectedPaymentCard.emitent
            val cardNumber = model.selectedPaymentCard.number.toString()

            val url =
                "https://test.xweb.ru/?provider=${emitent}&pos=${id}&emitent=${cardEmitent}&identifier=${cardNumber}&platType=0"

            with(binding.webView) {
                settings.allowFileAccessFromFileURLs = true
                settings.allowUniversalAccessFromFileURLs = true
                settings.databaseEnabled = true
                settings.allowContentAccess = true
                settings.allowFileAccess = true
                settings.javaScriptEnabled = true
                settings.javaScriptCanOpenWindowsAutomatically = true
                settings.domStorageEnabled = true

                CookieManager.getInstance().setAcceptCookie(true)
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                webViewClient = MyWebViewClient()
                webChromeClient = MyWebChromeClient()
            }

            binding.webView.loadUrl(url)
        } catch (e: Exception) {
            e.printStackTrace()
            findNavController().popBackStack()
        }
    }

    private fun isNetworkConnected(): Boolean {
        val cm =
            requireContext().getSystemService(AppCompatActivity.CONNECTIVITY_SERVICE) as ConnectivityManager
        return cm.activeNetworkInfo != null && cm.activeNetworkInfo!!.isConnected
    }

    inner class MyWebChromeClient : WebChromeClient() {
        private var mCustomViewCallback: CustomViewCallback? = null
        private var mOriginalOrientation = 0
        private var mCustomView: View? = null
        private var mOriginalSystemUiVisibility = 0

        override fun onHideCustomView() {
            (requireActivity().window.decorView as FrameLayout).removeView(mCustomView)
            mCustomView = null
            requireActivity().window.decorView.systemUiVisibility = mOriginalSystemUiVisibility
            requireActivity().requestedOrientation = mOriginalOrientation
            mCustomViewCallback!!.onCustomViewHidden()
            mCustomViewCallback = null
        }

        override fun onShowCustomView(
            paramView: View?,
            paramCustomViewCallback: CustomViewCallback?
        ) {
            if (mCustomView != null) {
                onHideCustomView()
                return
            }
            mCustomView = paramView
            mOriginalSystemUiVisibility = requireActivity().window.decorView.systemUiVisibility
            mOriginalOrientation = requireActivity().requestedOrientation
            mCustomViewCallback = paramCustomViewCallback
            (requireActivity().window.decorView as FrameLayout).addView(
                mCustomView,
                FrameLayout.LayoutParams(-1, -1)
            )
            requireActivity().window.decorView.systemUiVisibility =
                3846 or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        }

        override fun onPermissionRequest(request: PermissionRequest) {
            request.grant(request.resources)
        }

        override fun getDefaultVideoPoster(): Bitmap? {
            return if (mCustomView == null) {
                null
            } else BitmapFactory.decodeResource(
                requireActivity().applicationContext.resources,
                2130837573
            )
        }

        override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
            return true
        }
    }

    inner class MyWebViewClient : WebViewClient() {
        override fun onPageFinished(view: WebView?, url: String?) {
            super.onPageFinished(view, url)
        }

        override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?
        ): Boolean {
            val url = request?.url.toString()
            if ("oplata.end" in url) {
                findNavController().popBackStack()
            }
            return false
        }

        override fun onReceivedError(
            view: WebView?,
            request: WebResourceRequest?,
            error: WebResourceError?
        ) {
            super.onReceivedError(view, request, error)
            if (!isNetworkConnected()) {
                findNavController().popBackStack()
            }
        }

        override fun onReceivedHttpError(
            view: WebView?,
            request: WebResourceRequest?,
            errorResponse: WebResourceResponse?
        ) {
            super.onReceivedHttpError(view, request, errorResponse)
            if (!isNetworkConnected()) {
                findNavController().popBackStack()
            }
        }

        override fun onReceivedSslError(
            view: WebView?,
            handler: SslErrorHandler?,
            error: SslError?
        ) {
            super.onReceivedSslError(view, handler, error)
            if (!isNetworkConnected()) {
                findNavController().popBackStack()
            }
        }
    }
}