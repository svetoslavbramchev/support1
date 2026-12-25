package com.support.play.module.presentation.earning.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import androidx.recyclerview.widget.RecyclerView
import com.support.play.module.R
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.foundation.extension.hasValidResourceId
import com.support.play.module.presentation.earning.model.MilestoneViewType
import com.support.play.module.presentation.earning.model.SessionLibMilestone

internal class SessionLibMilestoneStepAdapter(
    private var milestoneViewType: MilestoneViewType,
    private var mDataList: MutableList<SessionLibMilestone>
) :
    RecyclerView.Adapter<SessionLibMilestoneStepAdapter.ViewHolder>() {
    private var mCurrentSpentTime: Long = 0
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return if (milestoneViewType == MilestoneViewType.NIGHT_SESSION) {
            ViewHolder(
                LayoutInflater.from(parent.context)
                    .inflate(R.layout.session_lib_row_milestone_night_session, parent, false)
            )
        } else {
            ViewHolder(
                LayoutInflater.from(parent.context)
                    .inflate(R.layout.session_lib_row_milestone, parent, false)
            )
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val stepInfo = mDataList[position]
        holder.bind(position, stepInfo)

    }

    override fun getItemCount(): Int {
        return mDataList.size
    }

    fun setCurrentTimeSpent(timeSpentInSecs: Long) {
        mCurrentSpentTime = timeSpentInSecs
        notifyItemRangeChanged(0, mDataList.size)
    }


    fun updateItems(myList: MutableList<SessionLibMilestone>, timeSpentInSecs: Long) {
        mCurrentSpentTime = timeSpentInSecs
        mDataList = myList
        notifyItemRangeChanged(0, mDataList.size)
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val context = itemView.context
        private val mTxtMilestoneStepName =
            itemView.findViewById<TextView>(context.hasValidResourceId("txtMilestoneStepName"))
        private val mTxtMilestoneStepReward =
            itemView.findViewById<TextView>(context.hasValidResourceId("txtMilestoneStepReward"))

        private val mMilestoneProgress =
            itemView.findViewById<ProgressBar>(context.hasValidResourceId("milestoneProgress"))
        private val mMilestoneStepIndicator =
            itemView.findViewById<AppCompatImageView>(context.hasValidResourceId("ivMilestoneStepIndicator"))

        private val mMilestoneStepIndicatorBackground =
            itemView.findViewById<AppCompatImageView>(context.hasValidResourceId("ivMilestoneStepIndicatorBackground"))

        fun bind(position: Int, item: SessionLibMilestone) {
            mTxtMilestoneStepName?.text = item.getStepName()
            if (position == mDataList.size.minus(1)) {
                if (milestoneViewType == MilestoneViewType.NIGHT_SESSION) {
                    mMilestoneStepIndicatorBackground?.setImageResource(R.drawable.session_lib_milestone_night_session_step_unfilled)
                } else {
                    mMilestoneStepIndicatorBackground?.setImageResource(R.drawable.session_lib_milestone_step_unfilled)
                }
            }
            val currency = if (SessionLibManager.isAppInXPMode()) SessionLibManager.getXpCurrencyValue() else "$"
            mTxtMilestoneStepReward?.text = currency.plus(item.rewardForMilestoneInUSD)
            mTxtMilestoneStepReward?.isSelected = item.isMilestoneCompleted
            setMileStoneProgress(mMilestoneProgress, item, mCurrentSpentTime)
            toggleMileStoneStepCompletion(mMilestoneStepIndicator, item, mCurrentSpentTime)
        }

        private fun setMileStoneProgress(
            view: ProgressBar,
            stepInfo: SessionLibMilestone,
            currentTimeSpent: Long
        ) {
            if (stepInfo.isMilestoneCompleted || currentTimeSpent > stepInfo.durationToCompleteMilestone) {
                view.progress = stepInfo.totalDurationInSec.toInt()
            } else {
                view.progress = stepInfo.getCurrentStepsProgress(currentTimeSpent)
            }
            view.max = stepInfo.totalDurationInSec.toInt()
        }

        private fun toggleMileStoneStepCompletion(
            image: ImageView,
            value: SessionLibMilestone?,
            currentTimeSpent: Long
        ) {
            if (value != null) {
                if (value.isMilestoneCompleted || currentTimeSpent > value.durationToCompleteMilestone) {
                    if (milestoneViewType == MilestoneViewType.NIGHT_SESSION) {
                        image.setImageResource(R.drawable.session_lib_milestone_night_session_step_completed)
                    } else {
                        image.setImageResource(R.drawable.session_lib_milestone_step_completed)
                    }
                } else {
                    if (milestoneViewType == MilestoneViewType.NIGHT_SESSION) {
                        image.setImageResource(R.drawable.session_lib_milestone_night_session_step_default)
                    } else {
                        image.setImageResource(R.drawable.session_lib_milestone_step_default)
                    }
                }
            }
        }
    }
}