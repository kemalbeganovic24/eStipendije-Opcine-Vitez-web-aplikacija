<#import "../dijelovi/okvir.ftlh" as o>
<@o.stranica naslov="Moj profil">
<h1>Moj profil</h1>
<p class="tiho">Podaci o studiju se prepisuju u svaku novu prijavu na konkurs.</p>
<@o.greskaForme/>
<form class="kartica forma" method="post" action="/profil?_method=PUT">
  <h2>Lični podaci</h2>
  <p class="siroko tiho">JMBG: <strong>${student.jmbg}</strong>, datum rođenja: <strong>${prikaz.datum(student.datumRodjenja)}</strong></p>
  <label class="siroko">Ime roditelja (neobavezno) <input name="imeRoditelja" value="${unos.imeRoditelja!}" maxlength="100"></label>
  <#include "kontakt.ftlh">
  <h2>Studij</h2>
  <#include "studij.ftlh">
  <label>Broj indeksa <input name="brojIndeksa" value="${unos.brojIndeksa!}" maxlength="50"></label>
  <h2>Račun za isplatu</h2>
  <label>Vrsta računa
    <select name="vrstaRacuna"><option value="">Nije uneseno</option><@o.opcije lista=vrsteRacuna izabrano=unos.vrstaRacuna!/></select>
  </label>
  <label>Broj računa <input name="brojRacuna" value="${unos.brojRacuna!}" maxlength="40"></label>
  <label class="siroko">Naziv banke <input name="nazivBanke" value="${unos.nazivBanke!}" maxlength="150"></label>
  <div class="radnje siroko"><button class="dugme glavno">Sačuvaj</button></div>
</form>
</@o.stranica>
