package com.attenance.app.view.fragment


import androidx.databinding.ViewDataBinding
import com.attenance.app.R
import com.attenance.app.baseClass.BaseFragment
import com.attenance.app.databinding.FragmentSampleBinding

class SampleFragment : BaseFragment<FragmentSampleBinding>() {




    override fun initView(mViewDataBinding: ViewDataBinding?) {
    }

    override fun getLayoutId(): Int =R.layout.fragment_sample

}
