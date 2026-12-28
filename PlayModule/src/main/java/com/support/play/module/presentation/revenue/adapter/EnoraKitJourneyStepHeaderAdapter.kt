package com.support.play.module.presentation.revenue.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import androidx.recyclerview.widget.RecyclerView
import com.support.play.module.R
import com.support.play.module.foundation.plugins.hasValidResourceId
import com.support.play.module.foundation.plugins.hide
import com.support.play.module.foundation.plugins.invisible
import com.support.play.module.foundation.plugins.toPx
import com.support.play.module.foundation.plugins.updateMargin
import com.support.play.module.presentation.revenue.model.JourneyViewType

internal class EnoraKitJourneyStepHeaderAdapter(private var milestoneViewType: JourneyViewType) :
    RecyclerView.Adapter<EnoraKitJourneyStepHeaderAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return if (milestoneViewType == JourneyViewType.NIGHT_SESSION) {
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
        holder.itemView.bringToFront()
        holder.itemView.requestLayout()
        holder.bind(holder.itemView.context)
    }

    override fun getItemCount(): Int {
        return 1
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

        fun bind(context: Context) {
            itemView.updateMargin(end = (-2).toPx())

            mMilestoneProgress?.hide()
            mTxtMilestoneStepReward?.invisible()
            mTxtMilestoneStepName?.text = context.getString(R.string.session_lib_go_milestone)

            if (milestoneViewType == JourneyViewType.NIGHT_SESSION) {
                mMilestoneStepIndicator.setImageResource(R.drawable.session_lib_milestone_night_session_step_start)
                mMilestoneStepIndicatorBackground.setImageResource(R.drawable.session_lib_milestone_night_session_step_unfilled)
            } else {
                mMilestoneStepIndicator.setImageResource(R.drawable.session_lib_milestone_step_start)
                mMilestoneStepIndicatorBackground.setImageResource(R.drawable.session_lib_milestone_step_unfilled)
            }
        }
    }
}