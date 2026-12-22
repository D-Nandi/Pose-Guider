package com.poseguider.app.ui.camera

import com.poseguider.app.domain.model.PoseGuide
import com.poseguider.app.domain.repository.PoseRepository
import com.poseguider.app.domain.usecase.CalculatePoseMatchUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CameraViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakePoseRepository : PoseRepository {
        override fun getPoseGuidesByCategory(category: String): Flow<List<PoseGuide>> = flowOf(emptyList())
        override fun getAllPoseGuides(): Flow<List<PoseGuide>> = flowOf(emptyList())
        override suspend fun getPoseGuideById(id: String): PoseGuide? = null
        override suspend fun saveCustomPoseGuide(guide: PoseGuide) = Unit
        override suspend fun deleteCustomPoseGuide(id: String) = Unit
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun portraitModeAndBlurIntensity_updateStateWithinBounds() {
        val vm = CameraViewModel(CalculatePoseMatchUseCase(), FakePoseRepository())
        assertEquals(ShootingMode.PHOTO, vm.uiState.value.shootingMode)

        vm.setShootingMode(ShootingMode.PORTRAIT)
        assertEquals(ShootingMode.PORTRAIT, vm.uiState.value.shootingMode)

        vm.setPortraitBlurIntensity(1.5f)
        assertEquals(1.0f, vm.uiState.value.portraitBlurIntensity, 0.001f)

        vm.setPortraitBlurIntensity(-0.2f)
        assertEquals(0.0f, vm.uiState.value.portraitBlurIntensity, 0.001f)
    }

    @Test
    fun toggleSubjectFocus_flipsFlag() {
        val vm = CameraViewModel(CalculatePoseMatchUseCase(), FakePoseRepository())
        assertTrue(vm.uiState.value.isSubjectFocusEnabled)

        vm.toggleSubjectFocus()
        assertFalse(vm.uiState.value.isSubjectFocusEnabled)

        vm.toggleSubjectFocus()
        assertTrue(vm.uiState.value.isSubjectFocusEnabled)
    }

    @Test
    fun setOutlineColor_updatesSelectedOutlineColorOption() {
        val vm = CameraViewModel(CalculatePoseMatchUseCase(), FakePoseRepository())
        assertEquals(OutlineColorOption.TOMATO, vm.uiState.value.outlineColor)

        vm.setOutlineColor(OutlineColorOption.CYAN)
        assertEquals(OutlineColorOption.CYAN, vm.uiState.value.outlineColor)

        vm.setOutlineColor(OutlineColorOption.WHITE)
        assertEquals(OutlineColorOption.WHITE, vm.uiState.value.outlineColor)
    }
}
