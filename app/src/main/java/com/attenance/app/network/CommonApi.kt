package com.attenance.app.network

import android.app.Application
import com.attenance.app.utility.SharedHelper
import com.attenance.app.utility.rx.SchedulersFacade

class  CommonApi constructor(
    var application: Application,
    val sharedHelper: SharedHelper,
    val api: ApiInterface,
    val schedulersFacade: SchedulersFacade
) {
}