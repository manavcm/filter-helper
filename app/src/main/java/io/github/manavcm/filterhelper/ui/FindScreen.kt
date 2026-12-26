package io.github.manavcm.filterhelper.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.manavcm.filterhelper.filter.*

private val volumes = listOf(0, 1, 5, 10, 25, 50, 100, 250, 500, 1000)
private fun volume(ml: Int) = when { ml < 1 -> "Less than 1 mL"; ml >= 1000 -> "1 litre"; else -> "$ml mL" }

@Composable
fun FindScreen(sample: Sample, onChange: (Sample) -> Unit, onAsk: (String) -> Unit) {
    val advice = FilterAdvisor.advise(sample)
    // The dark strip keeps the clock readable when the page scrolls under it.
    Column(Modifier.fillMaxSize().background(Look.Ink).statusBarsPadding().background(Look.Paper).verticalScroll(rememberScrollState())) {
        Answer(advice)
        Column(Modifier.widthIn(max = 640.dp).padding(horizontal = 20.dp).align(Alignment.CenterHorizontally)) {
            Spacer(Modifier.height(22.dp))
            Heading("Why this one")
            advice.reasons.forEach { Reason(it) }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { onAsk(question(sample)) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Look.Water),
            ) { Text("Ask the AI about my sample", style = MaterialTheme.typography.labelLarge) }

            Spacer(Modifier.height(30.dp))
            Heading("What is your sample in?")
            Choices(Liquid.entries, sample.liquid, { it.label }) { onChange(sample.copy(liquid = it)) }
            Spacer(Modifier.height(24.dp))
            Heading("What is it for?")
            Choices(Purpose.entries, sample.purpose, { it.label }) { onChange(sample.copy(purpose = it)) }
            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Heading("How much?", Modifier.weight(1f))
                Text(volume(sample.volumeMl), style = MaterialTheme.typography.titleMedium, color = Look.Water)
            }
            Slider(
                value = volumes.indexOf(sample.volumeMl).coerceAtLeast(0).toFloat(),
                onValueChange = { onChange(sample.copy(volumeMl = volumes[it.toInt()])) },
                valueRange = 0f..volumes.lastIndex.toFloat(),
                steps = volumes.size - 2,
                modifier = Modifier.semantics { contentDescription = "Volume, ${volume(sample.volumeMl)}" },
                colors = SliderDefaults.colors(thumbColor = Look.Ink, activeTrackColor = Look.Ink, inactiveTrackColor = Look.Line,
                    activeTickColor = Color.Transparent, inactiveTickColor = Color.Transparent),
            )
            Toggle("It contains protein", "Use a membrane that holds back little of it", sample.protein) { onChange(sample.copy(protein = it)) }
            Toggle("It looks cloudy", "You can see particles in it", sample.cloudy) { onChange(sample.copy(cloudy = it)) }

            Spacer(Modifier.height(26.dp))
            Heading("Other membranes")
            (advice.others + advice.avoid).forEach { Other(it) }
            Text("General guidance. Check the maker's chemical compatibility chart before you filter.",
                style = MaterialTheme.typography.bodyMedium, color = Look.Soft, modifier = Modifier.padding(top = 16.dp, bottom = 28.dp))
        }
    }
}

fun question(sample: Sample) = buildString {
    append("Which filter should I use for ${sample.purpose.label}? My sample is ${volume(sample.volumeMl).lowercase().replace("ml", "mL")} in ${sample.liquid.label.replaceFirstChar { if (sample.liquid == Liquid.DMSO) it else it.lowercaseChar() }}")
    if (sample.protein) append(", it contains protein")
    if (sample.cloudy) append(", it looks cloudy")
    append(".")
}

@Composable
private fun Answer(advice: Advice) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp)).background(Look.Ink)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 24.dp)) {
            Text("Your filter", Modifier.padding(top = 20.dp), style = MaterialTheme.typography.bodyLarge, color = Look.WaterLight)
            AnimatedContent(advice.best.membrane, transitionSpec = { (fadeIn() + slideInVertically { it / 3 }) togetherWith fadeOut() }, label = "membrane") {
                Text(it.label, Modifier.padding(top = 2.dp).semantics { heading() }, style = MaterialTheme.typography.displaySmall, color = Look.Paper)
            }
            Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                Fact("Pore size", "${advice.sample.purpose.poreUm} µm")
                Fact("Filter", advice.size)
            }
        }
        MembraneArt(advice.sample.purpose.poreUm, advice.sample.cloudy, Modifier.fillMaxWidth().height(176.dp).padding(top = 10.dp))
    }
}

@Composable
private fun Fact(name: String, value: String) = Column {
    Text(name, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF9DB5B4))
    Text(value, style = MaterialTheme.typography.titleMedium, color = Look.Paper)
}

@Composable
private fun Heading(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall, color = Look.Ink)

@Composable
private fun Reason(text: String) = Row(Modifier.padding(top = 10.dp)) {
    Box(Modifier.padding(top = 8.dp, end = 12.dp).size(7.dp).background(Look.Amber, CircleShape))
    Text(text, style = MaterialTheme.typography.bodyLarge, color = Look.Ink)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Choices(all: List<T>, chosen: T, label: (T) -> String, onPick: (T) -> Unit) = FlowRow(
    Modifier.padding(top = 12.dp).selectableGroup(),
    horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
) {
    all.forEach { item ->
        val on = item == chosen
        val back by animateColorAsState(if (on) Look.Ink else Look.Card, label = "chip")
        val shape = RoundedCornerShape(14.dp)
        Box(
            Modifier.clip(shape).background(back).border(1.dp, if (on) Look.Ink else Look.Line, shape)
                .selectable(on, role = Role.RadioButton) { onPick(item) }.heightIn(min = 48.dp).padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) { Text(label(item), style = MaterialTheme.typography.labelLarge, color = if (on) Look.Paper else Look.Ink) }
    }
}

@Composable
private fun Toggle(title: String, about: String, on: Boolean, onChange: (Boolean) -> Unit) = Row(
    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).toggleable(on, role = Role.Switch, onValueChange = onChange).padding(vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    Column(Modifier.weight(1f).padding(end = 12.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = Look.Ink)
        Text(about, style = MaterialTheme.typography.bodyMedium, color = Look.Soft)
    }
    Switch(on, null, colors = SwitchDefaults.colors(checkedTrackColor = Look.Water, uncheckedTrackColor = Look.Line, uncheckedBorderColor = Look.Line, uncheckedThumbColor = Color.White))
}

@Composable
private fun Other(choice: Choice) = Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
    Column(Modifier.weight(1f)) {
        Text(choice.membrane.label, style = MaterialTheme.typography.titleMedium, color = Look.Ink)
        Text(choice.membrane.about, style = MaterialTheme.typography.bodyMedium, color = Look.Soft)
    }
    Text(choice.note, Modifier.padding(start = 14.dp).widthIn(max = 124.dp), style = MaterialTheme.typography.bodyMedium,
        color = when (choice.fit) { Fit.GOOD -> Look.Water; Fit.LIMITED -> Look.AmberInk; Fit.AVOID -> Look.Red })
}
