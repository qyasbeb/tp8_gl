package bowling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires des classes Tour et DernierTour (visibilité package).
 */
class TourTest {

	private DernierTour dernier;
	private Tour tour9;


	@BeforeEach
	void setUp() {
		dernier = new DernierTour();
		tour9 = new Tour(9, dernier);
	}

	// ---------- Construction ----------

	@Test
	void numeroDeTourInvalide() {
		assertThrows(IllegalArgumentException.class, () -> new Tour(0, dernier));
		assertThrows(IllegalArgumentException.class, () -> new Tour(10, dernier));
	}

	@Test

	void tourNormalExigeUnSuivant() {
		assertThrows(IllegalArgumentException.class, () -> new Tour(1, null));
	}

	@Test
	void dernierTourEstLeNumeroDix() {
		assertEquals(10, dernier.getNumero());
		assertEquals(0, dernier.getBoulesLancees());
	}

	@Test
	void accesseursDuTour() {
		assertEquals(9, tour9.getNumero());
		assertEquals(dernier, tour9.getSuivant());
	}


	// ---------- Tour normal ----------

	@Test
	void tourNormalStrike() {
		tour9.enregistreLancer(10);
		assertTrue(tour9.estUnStrike());
		assertTrue(tour9.estTermine());
	}

	@Test
	void tourNormalSpare() {
		tour9.enregistreLancer(3);
		assertFalse(tour9.estTermine());
		tour9.enregistreLancer(7);
		assertTrue(tour9.estUnSpare());
		assertFalse(tour9.estUnStrike());

		assertTrue(tour9.estTermine());
	}

	@Test
	void tourNormalOuvert() {
		tour9.enregistreLancer(3);
		tour9.enregistreLancer(4);
		assertFalse(tour9.estUnSpare());
		assertEquals(7, tour9.scoreCumule());
	}

	@Test
	void tourNormalRefuseUnNombreNegatif() {
		assertThrows(IllegalArgumentException.class, () -> tour9.enregistreLancer(-1));
	}


	@Test
	void tourNormalRefuseDepassementDeDixQuilles() {
		tour9.enregistreLancer(6);
		assertThrows(IllegalArgumentException.class, () -> tour9.enregistreLancer(5));
	}

	@Test
	void tourNormalRefuseUnTroisiemeLancer() {
		tour9.enregistreLancer(1);
		tour9.enregistreLancer(1);
		assertThrows(IllegalStateException.class, () -> tour9.enregistreLancer(1));
	}

	@Test
	void enregistreLancerIndiqueSiLeTourContinue() {
		assertTrue(tour9.enregistreLancer(3), "Premier lancer : le tour continue");

		assertFalse(tour9.enregistreLancer(4), "Deuxième lancer : le tour est fini");
		Tour tour8 = new Tour(8, tour9);
		assertFalse(tour8.enregistreLancer(10), "Un strike termine le tour");
	}

	@Test
	void enregistreLancerDuDernierTourIndiqueSiLeTourContinue() {
		assertTrue(dernier.enregistreLancer(10));
		assertTrue(dernier.enregistreLancer(10));
		assertFalse(dernier.enregistreLancer(10));
	}

	@Test
	void bonusPourSpareEtPourStrike() {
		tour9.enregistreLancer(4);
		tour9.enregistreLancer(3);

		assertEquals(4, tour9.bonusPourSpare());
		assertEquals(7, tour9.bonusPourStrike());
	}

	@Test
	void deuxStrikesDeSuiteAvantLeDernierTour() {
		Tour tour8 = new Tour(8, tour9);
		tour8.enregistreLancer(10);
		tour9.enregistreLancer(10);
		dernier.enregistreLancer(5);
		dernier.enregistreLancer(3);
		// tour 8 : 10 + (10 + 5) = 25 ; tour 9 : 10 + 5 + 3 = 18 ; dernier tour : 8
		assertEquals(25, tour8.scoreCumule() - tour9.scoreCumule());
		assertEquals(25 + 18 + 8, tour8.scoreCumule());
	}


	@Test
	void toStringDuTour() {
		tour9.enregistreLancer(2);
		tour9.enregistreLancer(5);
		assertEquals("Tour# 9, premier Lancer: 2, secondLancer: 5", tour9.toString());
	}

	// ---------- Dernier tour ----------

	@Test
	void dernierTourSansSpareNiStrikeFinitApresDeuxLancers() {
		dernier.enregistreLancer(3);
		assertFalse(dernier.estTermine());
		dernier.enregistreLancer(4);
		assertTrue(dernier.estTermine());
		assertEquals(7, dernier.scoreCumule());

	}

	@Test
	void dernierTourAvecSpareAUnTroisiemeLancer() {
		dernier.enregistreLancer(3);
		dernier.enregistreLancer(7);
		assertFalse(dernier.estTermine());
		dernier.enregistreLancer(5);
		assertTrue(dernier.estTermine());
		assertEquals(15, dernier.scoreCumule());
	}

	@Test
	void dernierTourAvecStrike() {
		dernier.enregistreLancer(10);
		dernier.enregistreLancer(10);

		assertFalse(dernier.estTermine());
		dernier.enregistreLancer(10);
		assertTrue(dernier.estTermine());
		assertEquals(30, dernier.scoreCumule());
		assertEquals(20, dernier.bonusPourStrike());
	}

	@Test
	void dernierTourRefuseUnQuatriemeLancer() {
		dernier.enregistreLancer(10);
		dernier.enregistreLancer(10);
		dernier.enregistreLancer(10);
		assertThrows(IllegalStateException.class, () -> dernier.enregistreLancer(0));
	}

	@Test

	void dernierTourRefuseUnNombreNegatif() {
		assertThrows(IllegalArgumentException.class, () -> dernier.enregistreLancer(-1));
	}

	@Test
	void dernierTourToString() {
		dernier.enregistreLancer(10);
		dernier.enregistreLancer(2);
		dernier.enregistreLancer(3);
		assertEquals("Tour# 10, premier Lancer: 10, secondLancer: 2, Troisième lancer: 3", dernier.toString());
	}
}