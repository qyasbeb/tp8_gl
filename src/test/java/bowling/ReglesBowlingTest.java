package bowling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests complémentaires : validation des lancers, règles du dernier tour,
 * calculs de score, et comportement des classes Tour et DernierTour.
 */
class ReglesBowlingTest {

	private PartieMonoJoueur partie;


	@BeforeEach
	void setUp() {
		partie = new PartieMonoJoueur();
	}

	// ---------- Validation des lancers ----------

	@Test
	void refuseUnNombreNegatif() {
		assertThrows(IllegalArgumentException.class, () -> partie.enregistreLancer(-1));
	}

	@Test
	void refuseUnNombreSuperieurADix() {
		assertThrows(IllegalArgumentException.class, () -> partie.enregistreLancer(11));

	}

	@Test
	void refuseUnTourDepassantDixQuilles() {
		partie.enregistreLancer(6);
		assertThrows(IllegalArgumentException.class, () -> partie.enregistreLancer(5));
	}

	@Test
	void unLancerRefuseNeChangeRienALEtatDeLaPartie() {
		partie.enregistreLancer(6);
		assertThrows(IllegalArgumentException.class, () -> partie.enregistreLancer(5));
		assertEquals(1, partie.numeroTourCourant());
		assertEquals(2, partie.numeroProchainLancer());
		assertEquals(6, partie.score());
	}


	// ---------- Calculs de score ----------

	@Test
	void exempleDuSpareDeLEnonce() {
		partie.enregistreLancer(6);
		partie.enregistreLancer(4);
		partie.enregistreLancer(5);
		assertEquals(10 + 5 + 5, partie.score());
	}

	@Test
	void exempleDuStrikeDeLEnonce() {
		partie.enregistreLancer(10);
		partie.enregistreLancer(7);
		partie.enregistreLancer(2);

		assertEquals(19 + 9, partie.score());
	}

	@Test
	void troisStrikesDeSuiteDansLaRigole() {
		partie.enregistreLancer(10);
		partie.enregistreLancer(10);
		partie.enregistreLancer(10);
		assertEquals(60, partie.score());
	}

	@Test
	void strikeSuiviDUnSpare() {
		partie.enregistreLancer(10); // 10 + 7 + 3
		partie.enregistreLancer(7);
		partie.enregistreLancer(3); // 10 + 5

		partie.enregistreLancer(5);
		assertEquals(20 + 15 + 5, partie.score());
	}

	@Test
	void unSeulStrikeSansLancerSuivantNeDonneQueDixPoints() {
		partie.enregistreLancer(10);
		assertEquals(10, partie.score());
	}

	@Test
	void scoreInitialNul() {
		assertEquals(0, partie.score());
		assertFalse(partie.estTerminee());
	}


	@Test
	void tousLesSparesDe5() {
		lancerPlusieurs(21, 5);
		assertTrue(partie.estTerminee());
		assertEquals(150, partie.score());
	}

	// ---------- Dernier tour ----------

	@Test
	void dernierTourSansSpareNiStrikeSArreteApresDeuxLancers() {
		lancerPlusieurs(18, 0);
		assertEquals(10, partie.numeroTourCourant());
		assertTrue(partie.enregistreLancer(3));
		assertEquals(2, partie.numeroProchainLancer());
		assertFalse(partie.enregistreLancer(4));

		assertTrue(partie.estTerminee());
		assertEquals(7, partie.score());
	}

	@Test
	void dernierTourAvecSpareDonneUnLancerSupplementaire() {
		lancerPlusieurs(18, 0);
		assertTrue(partie.enregistreLancer(4));
		assertTrue(partie.enregistreLancer(6), "Spare : un 3e lancer est accordé");
		assertEquals(3, partie.numeroProchainLancer());
		assertFalse(partie.enregistreLancer(10));
		assertTrue(partie.estTerminee());
		assertEquals(20, partie.score());
	}

	@Test

	void dernierTourAvecStrikeDonneDeuxLancersSupplementaires() {
		lancerPlusieurs(18, 0);
		assertTrue(partie.enregistreLancer(10));
		assertTrue(partie.enregistreLancer(4));
		assertEquals(3, partie.numeroProchainLancer());
		assertFalse(partie.enregistreLancer(6), "Les quilles sont remises en place après le strike");
		assertTrue(partie.estTerminee());
		assertEquals(20, partie.score());
	}

	@Test
	void dernierTourStrikePuisStrikePuisStrike() {
		lancerPlusieurs(18, 0);
		lancerPlusieurs(3, 10);
		assertTrue(partie.estTerminee());
		assertEquals(30, partie.score());

	}

	@Test
	void dernierTourSecondLancerApresStrikePeutEtreUnStrike() {
		lancerPlusieurs(18, 0);
		partie.enregistreLancer(10);
		assertTrue(partie.enregistreLancer(10));
	}

	@Test
	void dernierTourNAPasDeBonusMaisLesStrikesPrecedentsEnRecoivent() {
		lancerPlusieurs(16, 0);
		partie.enregistreLancer(10); // tour 9 : 10 + 10 + 10
		partie.enregistreLancer(10); // tour 10 : strike
		partie.enregistreLancer(10);
		partie.enregistreLancer(10);

		assertEquals(30 + 30, partie.score());
	}

	@Test
	void numerotationDuTourEtDuLancerPendantLaPartie() {
		lancerPlusieurs(18, 1);
		assertEquals(10, partie.numeroTourCourant());
		assertEquals(1, partie.numeroProchainLancer());
		partie.enregistreLancer(1);
		assertEquals(2, partie.numeroProchainLancer());
		partie.enregistreLancer(1);
		assertEquals(0, partie.numeroTourCourant());
		assertEquals(0, partie.numeroProchainLancer());
	}

	@Test

	void partieTermineeRefuseTousLesLancers() {
		lancerPlusieurs(21, 5);
		assertThrows(IllegalStateException.class, () -> partie.enregistreLancer(0));
	}

	// Utilitaire
	private void lancerPlusieurs(int n, int quilles) {
		for (int i = 0; i < n; i++) {
			partie.enregistreLancer(quilles);
		}
	}
}