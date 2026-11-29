package com.kaikodev.ramreset
import com.kaikodev.ramreset.data.Pressure
import com.kaikodev.ramreset.data.SystemSnapshot
import org.junit.Assert.assertEquals
import org.junit.Test
class SystemSnapshotTest{
 private fun sample(a:Long,t:Long,l:Boolean=false)=SystemSnapshot(4_000_000_000,a,t,l,120000,10000,100000,64000,32000,0,80,32f,"Normal",null,null,1)
 @Test fun usedIsTotalMinusAvailable(){assertEquals(3_000_000_000,sample(1_000_000_000,100).estimatedUsed)}
 @Test fun percentIsCorrect(){assertEquals(75,sample(1_000_000_000,100).usedPercent)}
 @Test fun systemLowMemoryIsCritical(){assertEquals(Pressure.CRITICAL,sample(2_000_000_000,100,true).pressure)}
 @Test fun belowThresholdIsHigh(){assertEquals(Pressure.HIGH,sample(50,100).pressure)}
 @Test fun highUsageIsModerate(){assertEquals(Pressure.MODERATE,sample(400_000_000,100).pressure)}
}
