package com.attenance.app.view.activity

import android.os.Bundle
import androidx.databinding.ViewDataBinding
import com.attenance.app.R
import com.attenance.app.baseClass.BaseActivity
import com.attenance.app.databinding.ActivitySplashBinding
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import timber.log.Timber
import java.util.concurrent.TimeUnit


class SplashActivity : BaseActivity<ActivitySplashBinding>() {
    override fun getLayoutId(): Int =R.layout.activity_splash
    override fun initView(mViewDataBinding: ViewDataBinding?) {
        setContentView(R.layout.activity_splash)
        disposable.add(Observable.timer(3, TimeUnit.SECONDS)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .doOnError {  t->
                run {
                    Timber.d(t)
                }
            }
            .subscribe { aLong ->
                callIntent()
            })    }



    protected fun callIntent(){
        setIntent(MainActivity::class.java,0)
    }

}
